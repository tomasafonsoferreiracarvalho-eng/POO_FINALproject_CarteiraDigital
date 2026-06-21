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

import carteiradigital.helpers.Security;
import java.io.Serializable;
import java.security.PrivateKey;
import java.security.PublicKey;

/**
 * Representa uma transação de criptomoeda entre duas carteiras.
 * <p>
 * Cada transação guarda o utilizador de origem, o utilizador de destino, as
 * carteiras envolvidas, o valor transferido e o símbolo da criptomoeda.
 * </p>
 * <p>
 * A autenticidade da transação é garantida por assinatura digital: o remetente
 * assina a transação com a sua chave privada ({@link #sign}) e qualquer um pode
 * verificar a assinatura com a chave pública ({@link #validate}).
 * </p>
 *
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.0
 */
public class Transaction implements Serializable {

    /**
     * Nome do utilizador que envia a transação.
     */
    private String source;

    /**
     * Nome do utilizador que recebe a transação.
     */
    private String destination;

    /**
     * Assinatura digital da transação (em Base64).
     */
    private String sign;

    /**
     * Quantidade de criptomoeda transferida.
     */
    private double value;

    /**
     * Símbolo da criptomoeda transferida (ex: "BTC").
     */
    private String cryptoSymbol;

    /**
     * ID da carteira de origem.
     */
    private String sourceWalletId;

    /**
     * ID da carteira de destino.
     */
    private String destinationWalletId;

    /**
     * Cria uma nova transação entre duas carteiras.
     *
     * @param source nome do utilizador de origem
     * @param sourceWalletId ID da carteira de origem
     * @param destination nome do utilizador de destino
     * @param destinationWalletId ID da carteira de destino
     * @param value quantidade de criptomoeda a transferir
     * @param cryptoSymbol símbolo da criptomoeda (ex: "BTC")
     */
    public Transaction(String source, String sourceWalletId, String destination, String destinationWalletId,
            double value, String cryptoSymbol) {
        this.source = source;
        this.sourceWalletId = sourceWalletId;
        this.destination = destination;
        this.destinationWalletId = destinationWalletId;
        this.value = value;
        this.cryptoSymbol = cryptoSymbol;
    }

    /**
     * Assina digitalmente a transação com a chave privada do remetente. A
     * assinatura cobre o nome de origem, destino e valor.
     *
     * @param priv chave privada do utilizador de origem
     */
    public void sign(PrivateKey priv) {
        String data = this.source + this.destination + this.value;
        this.sign = Security.sign(data.getBytes(), priv);
    }

    
    /**
     * Valida a assinatura digital da transação usando a chave pública do
     * remetente. A chave pública é carregada do ficheiro "{source}.pub", cujo
     * caminho é resolvido automaticamente via
     * {@link User#resolveKeyPath(String)} para funcionar tanto no NetBeans como
     * ao correr o .jar diretamente.
     *
     * @return true se a assinatura for válida, false se a transação foi
     * adulterada
     */
    public boolean validate() {
        String data = this.source + this.destination + this.value;
        PublicKey pub = Security.loadPublicKey(User.resolveKeyPath(source + ".pub"));
        return Security.verify(data.getBytes(), this.sign, pub);
    }

    /**
     * Representação textual da transação. Formato: "origem -> destino = valor
     * MOEDA | valid: true/false"
     *
     * @return String com os detalhes da transação
     */
    @Override
    public String toString() {
        return this.source + " -> " + this.destination
                + " = "
                + this.value + " " + this.cryptoSymbol
                + " | valid: " + validate();
    }

    /**
     * Devolve o nome do utilizador de origem.
     *
     * @return nome do remetente
     */
    public String getSource() {
        return this.source;
    }

    /**
     * Devolve o nome do utilizador de destino.
     *
     * @return nome do destinatário
     */
    public String getDestination() {
        return this.destination;
    }

    /**
     * Devolve a assinatura digital em Base64.
     *
     * @return assinatura digital
     */
    public String getSign() {
        return this.sign;
    }

    /**
     * Devolve o valor da transação.
     *
     * @return quantidade de criptomoeda transferida
     */
    public double getValue() {
        return this.value;
    }

    /**
     * Devolve o símbolo da criptomoeda desta transação.
     *
     * @return símbolo, ex: "BTC"
     */
    public String getCryptoSymbol() {
        return this.cryptoSymbol;
    }

    /**
     * Devolve o ID da carteira de origem.
     *
     * @return ID da carteira de origem
     */
    public String getSourceWalletId() {
        return this.sourceWalletId;
    }

    /**
     * Devolve o ID da carteira de destino.
     *
     * @return ID da carteira de destino
     */
    public String getDestinationWalletId() {
        return this.destinationWalletId;
    }
    private static final long serialVersionUID = 202604241516L;

}
