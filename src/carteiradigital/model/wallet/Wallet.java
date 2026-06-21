//:::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
//::                                                                         ::
//::     Antonio Manuel Rodrigues Manso                                      ::
//::                                                                         ::
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R        ::
//::     Escola Superior de Tecnologia de Tomar                              ::
//::     e-mail: manso@ipt.pt                                                ::
//::     url   : http://orion.ipt.pt/~manso                                  ::
//::                                                                         ::
//::     This software was build with the purpose of investigate and         ::
//::     learning.                                                           ::
//::     Some things were changed by the students:                           ::
//::     Pedro Lopes Nº27228 and Tomás Carvalho Nº28175.                     ::
//::                                                                         ::
//::                                                               (c)2026   ::
//:::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
 //////////////////////////////////////////////////////////////////////////////

package carteiradigital.model.wallet;

import carteiradigital.model.crypto.Cryptocurrency;
import carteiradigital.model.crypto.CurrencyConverter;
import java.io.Serializable;
import java.util.HashMap;

/**
 * Representa uma carteira digital associada a um utilizador.
 *
 * Uma carteira mantém saldos independentes para cada criptomoeda suportada,
 * usando um {@code HashMap} onde a chave é o símbolo da moeda e o valor é o
 * saldo.
 *
 *
 * A interface {@code Serializable} permite que a carteira seja guardada em
 * ficheiro (.dat) e carregada novamente quando a aplicação é reiniciada.
 *
 *
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.0
 */
public class Wallet implements Serializable {

    /**
     * Nome do utilizador dono desta carteira.
     */
    private String nameOfOwner;
    /**
     * Identificador único desta carteira (ex: "tomas_wallet_1").
     */
    private String walletId;
    /**
     * Mapa de saldos: chave = símbolo da moeda, valor = saldo.
     */
    private HashMap<String, Double> balances; //saldo

    /**
     * Devolve o nome do utilizador dono desta carteira.
     *
     * @return nome do dono
     */
    public String getNameOfOwner() {
        return this.nameOfOwner;
    }

    /**
     * Devolve o identificador único desta carteira.
     *
     * @return ID da carteira
     */
    public String getWalletId() {
        return this.walletId;
    }

    /**
     * Devolve o mapa completo de saldos desta carteira.
     *
     * @return HashMap com símbolo da moeda como chave e saldo como valor
     */
    public HashMap<String, Double> getBalances() {
        return this.balances;
    }

    /**
     * Cria uma nova carteira com saldo zero em todas as criptomoedas.
     *
     * @param nameOfOwner nome do utilizador dono da carteira
     * @param walletId identificador único desta carteira
     */
    public Wallet(String nameOfOwner, String walletId) {
        this.nameOfOwner = nameOfOwner;
        this.walletId = walletId;
        this.balances = new HashMap<>();
        for (Cryptocurrency crypto : Cryptocurrency.ALL) {
            balances.put(crypto.getSymbol(), 0.0);
            //inicializa o saldo a 0
            /*o ciclo for vai iterar cada valor na lista{} achar o certo e devolver o tipo*/
        }
    }

    /**
     * Deposita uma quantidade de uma criptomoeda nesta carteira.
     *
     * @param crypto criptomoeda a depositar
     * @param amount quantidade a depositar
     * @throws IllegalArgumentException se o valor for zero ou negativo
     */
    public void deposit(Cryptocurrency crypto, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("O valor tem de ser positivo.");
        } else {
            double current = balances.getOrDefault(crypto.getSymbol(), 0.0);
            balances.put(crypto.getSymbol(), current + amount);
        }
    }

    /**
     * Levanta uma quantidade de uma criptomoeda desta carteira.
     *
     * @param crypto criptomoeda a levantar
     * @param amount quantidade a levantar
     * @throws IllegalArgumentException se o valor for zero/negativo ou saldo
     * insuficiente
     */
    public void withdraw(Cryptocurrency crypto, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("O valor tem de ser positivo.");
        } else if (balances.getOrDefault(crypto.getSymbol(), 0.0) < amount) {
            throw new IllegalArgumentException("Precisa de ter um valor maior que o que quer retirar.");
        } else {
            double current = balances.getOrDefault(crypto.getSymbol(), 0.0);
            balances.put(crypto.getSymbol(), current - amount);
        }
    }

    /**
     * Devolve o saldo de uma criptomoeda específica nesta carteira.
     *
     * @param crypto a criptomoeda a consultar
     * @return saldo atual nessa criptomoeda (0.0 se nunca foi depositado)
     */
    public double getBalance(Cryptocurrency crypto) {
        return balances.getOrDefault(crypto.getSymbol(), 0.0);
    }

    /**
     * Calcula o valor total da carteira convertido para Euros. Soma o valor em
     * euros de todas as criptomoedas com saldo positivo.
     *
     * @return valor total da carteira em Euros
     */
    public double getTotalInEuro() {
        double total = 0.0;
        for (Cryptocurrency crypto : Cryptocurrency.ALL) {
            double saldo = balances.getOrDefault(crypto.getSymbol(), 0.0);
            total += CurrencyConverter.toEuro(saldo, crypto);
        }
        return total;
    }

    /**
     * Verifica se duas carteiras são iguais comparando o seu identificador
     * único.
     *
     * @param obj objeto a comparar
     * @return true se os IDs forem iguais, false caso contrário
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Wallet other = (Wallet) obj;
        return this.walletId.equals(other.walletId);
    }
    private static final long serialVersionUID = 202605190002L;
}
