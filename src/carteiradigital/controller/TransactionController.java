//=============================================================================
//::     Pedro Lopes — Nº27228
//::     Tomás Carvalho — Nº28175
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R
//::     Escola Superior de Tecnologia de Tomar
//::     (c) 2026
//=============================================================================
package carteiradigital.controller;

import carteiradigital.model.crypto.Cryptocurrency;
import carteiradigital.model.wallet.Transaction;
import carteiradigital.model.wallet.Wallet;
import carteiradigital.helpers.Utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de transferências entre carteiras.
 *
 * Orquestra o processo completo de uma transferência: validação das carteiras,
 * verificação de propriedade, assinatura digital, débito e crédito dos saldos,
 * e registo na blockchain.
 *
 *
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.0
 */
public class TransactionController {

    /**
     * Referência ao controlador principal — injetado no construtor.
     */
    private final AppController app;

    /**
     * Cria o controlador de transações com injeção de dependência.
     *
     * @param app o controlador principal da aplicação
     */
    public TransactionController(AppController app) {
        this.app = app;
    }

    /**
     * Procura uma carteira pelo seu ID na lista global de carteiras.
     *
     * @param walletId ID da carteira a procurar
     * @return a carteira encontrada, ou null se não existir
     */
    private Wallet findWalletById(String walletId) {
        for (Wallet w : app.getWallets()) {
            if (w.getWalletId().equals(walletId)) {
                return w;
            }
        }
        return null;
    }

    /**
     * Executa uma transferência de criptomoeda entre duas carteiras.
     *
     * Processo:
     *
     * Valida que as carteiras existem Verifica que o utilizador logado é dono
     * da carteira de origem Cria e assina digitalmente a transação Debita a
     * carteira de origem Credita a carteira de destino Regista a transação na
     * blockchain Persiste as carteiras no disco
     *
     *
     *
     * @param sourceWalletId ID da carteira de origem
     * @param destinationWalletId ID da carteira de destino
     * @param amount quantidade a transferir
     * @param crypto criptomoeda a transferir
     * @throws IllegalArgumentException se alguma carteira não existir ou o
     * utilizador não for dono da carteira de origem
     * @throws IOException se não for possível guardar os dados
     */
    public void transfer(String sourceWalletId, String destinationWalletId,
            double amount, Cryptocurrency crypto) throws IOException {

        if (!app.isLoggedIn()) {
            throw new IllegalArgumentException("Tens de fazer login primeiro.");
        }

        if (sourceWalletId == null || sourceWalletId.isBlank()) {
            throw new IllegalArgumentException("Carteira de origem inválida.");
        }

        if (destinationWalletId == null || destinationWalletId.isBlank()) {
            throw new IllegalArgumentException("Carteira de destino inválida.");
        }

        if (sourceWalletId.equals(destinationWalletId)) {
            throw new IllegalArgumentException("Não podes transferir para a mesma carteira.");
        }

        if (crypto == null) {
            throw new IllegalArgumentException("Criptomoeda inválida.");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("O valor tem de ser positivo.");
        }

        Wallet source = findWalletById(sourceWalletId);

        if (source == null) {
            throw new IllegalArgumentException("Carteira de origem não encontrada.");
        }

        if (!source.getNameOfOwner().equals(app.getCurrentUser().getName())) {
            throw new IllegalArgumentException("Não és o dono da carteira de origem.");
        }

        Wallet dest = findWalletById(destinationWalletId);

        if (dest == null) {
            throw new IllegalArgumentException("Carteira de destino não encontrada.");
        }

        if (source.getBalance(crypto) < amount) {
            throw new IllegalArgumentException("Saldo insuficiente para transferir.");
        }

        Transaction transaction = new Transaction(
                source.getNameOfOwner(), sourceWalletId,
                dest.getNameOfOwner(), destinationWalletId,
                amount, crypto.getSymbol()
        );

        transaction.sign(app.getCurrentUser().getPriv());

        String data = Utils.toBase64(transaction);

        // Primeiro tenta registar a transação na blockchain.
        // Se isto falhar, os saldos ainda não foram alterados.
        app.getBlockchain().add(data);

        // Só depois de a blockchain aceitar é que os saldos são alterados.
        source.withdraw(crypto, amount);
        dest.deposit(crypto, amount);

        app.saveWallets();
    }

    /**
     * Devolve todas as transações da blockchain onde o utilizador atual
     * participa. Percorre todos os blocos a partir do bloco 1 (ignora o bloco
     * génesis). Blocos que não contêm transações são ignorados silenciosamente.
     *
     * @return lista de transações do utilizador atual (pode estar vazia)
     */
    public List<Transaction> getTransactionOfCurrentOwner() {
        List<Transaction> result = new ArrayList<>();
        String userName = app.getCurrentUser().getName();

        for (int i = 1; i < app.getBlockchain().getChain().size(); i++) {
            try {
                Transaction t = Utils.fromBase64(app.getBlockchain().getChain().get(i).getData());
                if (t.getSource().equals(userName) || t.getDestination().equals(userName)) {
                    result.add(t);
                }
            } catch (Exception e) {
                // bloco não contém uma transação — ignora
            }
        }
        return result;
    }
}
