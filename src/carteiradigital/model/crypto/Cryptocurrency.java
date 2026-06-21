//=============================================================================
//::     Pedro Lopes — Nº27228
//::     Tomás Carvalho — Nº28175
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R
//::     Escola Superior de Tecnologia de Tomar
//::     (c) 2026
//=============================================================================
package carteiradigital.model.crypto;

import java.io.Serializable;

/**
 * Representa uma criptomoeda suportada pelo sistema de Carteira Digital.
 *
 * Esta classe utiliza o padrão de instâncias constantes — o construtor é
 * privado e só existem as 5 criptomoedas definidas como constantes públicas.
 * Cada instância guarda o símbolo, o nome completo e a taxa de câmbio para
 * Euro.
 *
 *
 * A interface {@code Serializable} permite que os objetos desta classe sejam
 * convertidos em bytes e guardados em ficheiro (.dat), ou enviados pela rede.
 *
 *
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.0
 */
public class Cryptocurrency implements Serializable {

    /**
     * Bitcoin — a criptomoeda original baseada em Proof of Work.
     */
    public static final Cryptocurrency BTC = new Cryptocurrency("BTC", "Bitcoin", 92000.00);
    /**
     * Ethereum — criptomoeda que utiliza Proof of Stake desde 2022.
     */
    public static final Cryptocurrency ETH = new Cryptocurrency("ETH", "Ethereum", 1750.00);
    /**
     * Dogecoin — criptomoeda criada como meme, baseada em Litecoin.
     */
    public static final Cryptocurrency DOGE = new Cryptocurrency("DOGE", "Dogecoin", 0.18);
    /**
     * IOTA — criptomoeda orientada a dispositivos IoT (Internet of Things).
     */
    public static final Cryptocurrency IOTA = new Cryptocurrency("IOTA", "IoT", 0.055);
    /**
     * IOTA — criptomoeda orientada a dispositivos IoT (Internet of Things).
     */
    public static final Cryptocurrency AXS = new Cryptocurrency("AXS", "Axie Infinity", 1.05);
    
    public static final Cryptocurrency TMC = new Cryptocurrency("TMC", "Templar Coin", 100);
    /**
     * Array com todas as criptomoedas disponíveis no sistema. Útil para popular
     * JComboBox.
     */
    public static final Cryptocurrency[] ALL = {BTC, ETH, DOGE, IOTA, AXS, TMC};

    /**
     * Nome completo da criptomoeda (ex: "Bitcoin").
     */
    private final String name;
    /**
     * Símbolo da criptomoeda (ex: "BTC").
     */
    private final String symbol;
    /**
     * Taxa de câmbio: quanto vale 1 unidade desta moeda em Euros.
     */
    private final double exchangeRateToEuro;

    /*o final serve para garantir que os valores nunca são mudados*/
    /**
     * Construtor privado — só as constantes desta classe podem criar
     * instâncias. Isto garante que só existem exatamente as 5 moedas definidas
     * no sistema.
     *
     * @param symbol símbolo da moeda (ex: "BTC")
     * @param name nome completo da moeda (ex: "Bitcoin")
     * @param exchangeRateToEuro taxa de câmbio: valor de 1 unidade em Euros
     */
    private Cryptocurrency(String symbol, String name, double exchangeRateToEuro) {
        this.symbol = symbol;
        this.name = name;
        this.exchangeRateToEuro = exchangeRateToEuro;
    }

    /**
     * Devolve o nome completo da criptomoeda.
     *
     * @return nome completo, ex: "Bitcoin"
     */
    public final String getNameOfCryptocurrency() {
        /*exitse um metodo como getName*/
        return this.name;
    }

    /**
     * Devolve o símbolo da criptomoeda.
     *
     * @return símbolo, ex: "BTC"
     */
    public final String getSymbol() {
        return this.symbol;
    }

    /**
     * Devolve a taxa de câmbio para Euro. Representa quanto vale 1 unidade
     * desta moeda em Euros.
     *
     * @return taxa de câmbio em Euros
     */
    public final double getExchangeRateToEuro() {
        return this.exchangeRateToEuro;
    }

    /**
     * Converte uma quantidade desta criptomoeda para Euros.
     *
     * @param amount quantidade em criptomoeda (deve ser positivo)
     * @return valor equivalente em Euros
     */
    public final double toEuro(double amount) {
        return amount * getExchangeRateToEuro();
        /*em estudo apercebi-me que era de melhor grado e profissionalismo usar os getters*/
    }

    /**
     * Representação textual da criptomoeda com símbolo, nome e taxa de câmbio.
     * Formato: "BTC - Bitcoin (1 BTC = 92 000,00 €)"
     *
     * @return String formatada para apresentação ao utilizador
     */
    @Override
    public final String toString() {
        return getSymbol() + " - " + getNameOfCryptocurrency()
                + " (1 " + getSymbol() + " = "
                + String.format("%,.2f", getExchangeRateToEuro()) + " €)";
    }

    private static final long serialVersionUID = 202605190001L;
}
