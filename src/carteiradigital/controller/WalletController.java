//=============================================================================
//::     Pedro Lopes — Nº27228
//::     Tomás Carvalho — Nº28175
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R
//::     Escola Superior de Tecnologia de Tomar
//::     (c) 2026
//=============================================================================
package carteiradigital.controller;

import carteiradigital.helpers.Security;
import carteiradigital.helpers.Utils;
import carteiradigital.model.crypto.Cryptocurrency;
import carteiradigital.model.wallet.Transaction;
import carteiradigital.model.wallet.Wallet;

import java.io.IOException;
import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador responsável pela gestão das carteiras digitais.
 *
 * Permite criar uma carteira por utilizador, consultar saldos, efetuar
 * depósitos pelo SYSTEM, apagar carteiras e converter criptomoedas dentro da
 * mesma carteira.
 *
 * Este controlador comunica com o AppController para aceder ao utilizador
 * autenticado, à lista de carteiras e à blockchain.
 *
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.0
 */
public class WalletController {

    /**
     * Referência ao controlador principal — injetado no construtor.
     */
    private final AppController app;

    /**
     * Cria o controlador de carteiras com injeção de dependência.
     *
     * @param app o controlador principal da aplicação
     */
    public WalletController(AppController app) {
        this.app = app;
    }

    /**
     * Cria uma nova carteira para o utilizador com sessão ativa. O ID da
     * carteira é gerado automaticamente com o formato "nome_wallet_N".
     *
     * @param walletNome nome base para identificar a carteira
     * @return a nova carteira criada com saldo zero
     * @throws IllegalStateException se não houver sessão ativa
     * @throws IOException se não for possível guardar as carteiras
     */
    public Wallet createWallet(String walletNome) throws IOException {
        if (!app.isLoggedIn()) {
            throw new IllegalStateException("Tens de fazer login primeiro.");
        }

        for (Wallet wallet : app.getWallets()) {
            if (wallet.getNameOfOwner().equalsIgnoreCase(app.getCurrentUser().getName())) {
                throw new IllegalStateException("Este utilizador já tem uma carteira criada.");
            }
        }

        String walletId = app.getCurrentUser().getName() + "_wallet_1";

        Wallet wallet = new Wallet(app.getCurrentUser().getName(), walletId);

        app.getWallets().add(wallet);
        app.saveWallets();

        return wallet;
    }

    /**
     * Devolve todas as carteiras do utilizador com sessão ativa.
     *
     * @return lista de carteiras do utilizador atual
     */
    public List<Wallet> getWalletsOfCurrentUser() {
        List<Wallet> result = new ArrayList<>();
        for (Wallet wallet : app.getWallets()) {
            if (wallet.getNameOfOwner().equals(app.getCurrentUser().getName())) {
                result.add(wallet);
            }
        }
        return result;
    }

    /**
     * Devolve o saldo de uma criptomoeda numa carteira específica.
     *
     * @param walletId ID da carteira a consultar
     * @param crypto criptomoeda a consultar
     * @return saldo da carteira nessa moeda, ou 0.0 se a carteira não existir
     */
    public double getBalance(String walletId, Cryptocurrency crypto) {
        for (Wallet wallet : app.getWallets()) {
            if (wallet.getWalletId().equals(walletId)) {
                return wallet.getBalance(crypto);
            }
        }
        return 0.0;
    }

    /**
     * Deposita criptomoeda numa carteira em nome do SYSTEM. O SYSTEM assina a
     * transação com a sua chave privada e esta é registada na blockchain.
     *
     * @param walletId ID da carteira de destino
     * @param crypto criptomoeda a depositar
     * @param amount quantidade a depositar
     * @throws IllegalStateException se a carteira não for encontrada
     * @throws IOException se não for possível guardar os dados
     */
    public void systemDeposit(String walletId, Cryptocurrency crypto, double amount) throws IOException {
        Wallet wallet = null;

        for (Wallet w : app.getWallets()) {
            if (w.getWalletId().equals(walletId)) {
                wallet = w;
                break;
            }
        }

        if (wallet == null) {
            throw new IllegalStateException("Wallet not found.");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("O valor do depósito tem de ser positivo.");
        }

        Transaction t = new Transaction(
                "SYSTEM", "system_wallet",
                wallet.getNameOfOwner(), walletId,
                amount, crypto.getSymbol()
        );
        
        PrivateKey systemKey = Security.loadPrivateKey(
            carteiradigital.model.wallet.User.resolveKeyPath("SYSTEM.priv"),
            "123qwe".toCharArray()
        );

        t.sign(systemKey);

        // Primeiro tenta registar o depósito na blockchain.
        // Se isto falhar, o saldo ainda não foi alterado.
        app.getBlockchain().add(Utils.toBase64(t));

        // Só depois de o bloco ser criado é que o saldo é alterado.
        wallet.deposit(crypto, amount);

        app.saveWallets();
    }

    /**
     * Apaga uma carteira do sistema. Só é possível apagar carteiras com saldo
     * zero em todas as moedas.
     *
     * @param walletId ID da carteira a apagar
     * @throws IllegalArgumentException se a carteira não existir ou tiver saldo
     * @throws IOException se não for possível guardar os dados
     */
    public void deleteWallet(String walletId) throws IOException {
        Wallet wallet = null;
        for (Wallet w : app.getWallets()) {
            if (w.getWalletId().equals(walletId)) {
                wallet = w;
                break;
            }
        }
        if (wallet == null) {
            throw new IllegalArgumentException("Carteira não encontrada.");
        }
        if (wallet.getTotalInEuro() > 0) {
            throw new IllegalArgumentException("Não podes apagar uma carteira com saldo!");
        }
        app.getWallets().remove(wallet);
        app.saveWallets();
    }

    /**
     * Transfere todo o saldo de uma carteira para outra e apaga a carteira de
     * origem. Usado quando o utilizador quer apagar uma carteira que ainda tem
     * saldo.
     *
     * @param sourceWalletId ID da carteira a apagar (origem)
     * @param destWalletId ID da carteira de destino
     * @throws IllegalArgumentException se alguma carteira não for encontrada
     * @throws IOException se não for possível guardar os dados
     */
    public void transferAndDelete(String sourceWalletId, String destWalletId) throws IOException {
        Wallet source = null;
        Wallet dest = null;
        for (Wallet w : app.getWallets()) {
            if (w.getWalletId().equals(sourceWalletId)) {
                source = w;
            }
            if (w.getWalletId().equals(destWalletId)) {
                dest = w;
            }
        }
        if (source == null) {
            throw new IllegalArgumentException("Carteira origem não encontrada.");
        }
        if (dest == null) {
            throw new IllegalArgumentException("Carteira destino não encontrada.");
        }

        for (Cryptocurrency crypto : Cryptocurrency.ALL) {
            double saldo = source.getBalance(crypto);
            if (saldo > 0) {
                source.withdraw(crypto, saldo);
                dest.deposit(crypto, saldo);
            }
        }
        app.getWallets().remove(source);
        app.saveWallets();
    }

    /**
     * Devolve todas as carteiras do sistema — usado pelo utilizador ADMIN.
     *
     * @return lista de carteiras de todos os utilizadores
     */
    public List<Wallet> getAllWallets() {
        return app.getWallets();
    }

    /**
     * Verifica se o utilizador atual é administrador.
     *
     * @return true se o utilizador logado se chama "ADMIN"
     */
    public boolean isAdmin() {
        return app.getCurrentUser().getName().equalsIgnoreCase("ADMIN");
    }

    /**
     * Converte uma quantidade de uma criptomoeda para outra dentro da mesma
     * carteira. A conversão é registada na blockchain como uma transação
     * especial.
     *
     * @param walletId ID da carteira onde se faz a conversão
     * @param from criptomoeda de origem
     * @param to criptomoeda de destino
     * @param amount quantidade a converter
     * @throws IllegalArgumentException se a carteira não existir ou saldo
     * insuficiente
     * @throws IOException se não for possível guardar os dados
     */
    public void convertCrypto(String walletId, Cryptocurrency from,
            Cryptocurrency to, double amount) throws IOException {

        Wallet wallet = null;

        for (Wallet w : app.getWallets()) {
            if (w.getWalletId().equals(walletId)) {
                wallet = w;
                break;
            }
        }

        if (wallet == null) {
            throw new IllegalArgumentException("Carteira não encontrada.");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("O valor tem de ser positivo.");
        }

        if (from.equals(to)) {
            throw new IllegalArgumentException("A moeda de origem e destino não podem ser iguais.");
        }

        if (wallet.getBalance(from) < amount) {
            throw new IllegalArgumentException("Saldo insuficiente para converter.");
        }

        double resultado = carteiradigital.model.crypto.CurrencyConverter.convert(amount, from, to);

        Transaction t = new Transaction(
                app.getCurrentUser().getName(), walletId,
                app.getCurrentUser().getName(), walletId,
                amount, from.getSymbol() + "->" + to.getSymbol()
        );

        t.sign(app.getCurrentUser().getPriv());

        // Primeiro tenta registar a conversão na blockchain.
        // Se isto falhar, os saldos ainda não foram alterados.
        app.getBlockchain().add(Utils.toBase64(t));

        // Só depois de a blockchain aceitar a operação é que alteramos os saldos.
        wallet.withdraw(from, amount);
        wallet.deposit(to, resultado);

        app.saveWallets();
    }
}
