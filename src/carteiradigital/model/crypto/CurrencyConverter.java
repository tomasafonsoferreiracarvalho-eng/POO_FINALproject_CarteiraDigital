//=============================================================================
//::     Pedro Lopes — Nº27228
//::     Tomás Carvalho — Nº28175
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R
//::     Escola Superior de Tecnologia de Tomar
//::     (c) 2026
//=============================================================================
package carteiradigital.model.crypto;

/**
 * Utilitário de conversão entre criptomoedas e moedas fiat (Euro e Dólar).
 *
 * Esta classe só tem métodos estáticos — não faz sentido criar objetos dela,
 * tal como não faz sentido criar um objeto de uma calculadora. O construtor é
 * privado para impedir a criação de instâncias.
 *
 *
 * Todas as conversões entre criptomoedas usam o Euro como moeda intermediária
 * (pivot): Cripto A → Euros → Cripto B Conversão feita usando Regra Três
 * Simples, ensinada no 2ºciclo
 *
 *
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.0
 */

public class CurrencyConverter {

    /**
     * Taxa de câmbio fixa de Euro para Dólar americano.
     */
    private static final double EUR_TO_USD = 1.08;

    /**
     * Construtor privado — impede a criação de instâncias desta classe
     * utilitária.
     */
    private CurrencyConverter() {
    }

    /**
     * Converte uma quantidade de uma criptomoeda para outra.
     *
     * Usa o Euro como moeda intermediária (pivot):
     *
     * Converte a quantidade de origem para Euros Converte os Euros para a moeda
     * de destino
     *
     * Exemplo: 10 DOGE → Euros → BTC
     *
     *
     * @param amount quantidade na moeda de origem
     * @param from criptomoeda de origem
     * @param to criptomoeda de destino
     * @return quantidade equivalente na moeda de destino
     */
    public static double convert(double amount, Cryptocurrency from, Cryptocurrency to) {
        double euros = from.toEuro(amount);
        return euros / to.getExchangeRateToEuro();
    }

    /**
     * Converte uma quantidade de criptomoeda para Euros.
     *
     * @param amount quantidade em criptomoeda
     * @param crypto a criptomoeda a converter
     * @return valor equivalente em Euros
     */
    public static double toEuro(double amount, Cryptocurrency crypto) {
        return crypto.toEuro(amount);
    }

    /**
     * Converte uma quantidade de criptomoeda para Dólares americanos (USD). A
     * conversão passa primeiro pelo Euro e depois aplica a taxa EUR/USD.
     *
     * @param amount quantidade em criptomoeda
     * @param crypto a criptomoeda a converter
     * @return valor equivalente em Dólares americanos
     */
    public static double toUSD(double amount, Cryptocurrency crypto) {
        return toEuro(amount, crypto) * EUR_TO_USD;
    }

    /*explicando melhor o porque destes trés métodos anteriores, para fazer uma conversão,
    tecnicamente pegamos na moeda que temos e convertemos em outra certo?
    aqui é quase isso, vamor pegar por exemplo na dodge passar para euro e depois para btc.
    Mas como fazemos isso? Fácil fazendo uma regra três simples
    tenho X DOGE
    1 DOGE = 0.18 EUR
    1 BTC  = 92000 EUR

    X DOGE → euros → BTC

    euros = X * 0.18
    BTC   = euros / 92000
     */
}
