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

package carteiradigital.model.blockchain;

import carteiradigital.helpers.Security;
import carteiradigital.helpers.Utils;
import carteiradigital.model.wallet.Transaction;

import java.io.IOException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.MessageDigest;
import java.util.HexFormat;

public class BlockPOS extends Block {

    private String validator;  // nome do utilizador validador
    private String signature;  // assinatura digital do validador

    // -------------------------------------------------------
    // Método auxiliar — calcula SHA-256
    // -------------------------------------------------------
    private static String calcHash(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(data.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return "";
        }
    }

    // -------------------------------------------------------
    // Método auxiliar — corta string
    // -------------------------------------------------------
    private static String cut(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() > max ? s.substring(0, max) : s;
    }

    /**
     * Cria o bloco génesis do POS.
     *
     * @return bloco génesis
     */
    public static BlockPOS createGenesis() {
        return new BlockPOS();
    }

    /**
     * Construtor privado para o bloco génesis.
     */
    private BlockPOS() {
        super("00000000000", "Genesis Block");
        this.validator = "SYSTEM";

        Transaction genesis = new Transaction("SYSTEM", "system_wallet",
                "SYSTEM", "system_wallet", 0, "BTC");

        PrivateKey privateKey = Security.loadPrivateKey(carteiradigital.model.wallet.User.resolveKeyPath("SYSTEM.priv"), "123qwe".toCharArray());

        genesis.sign(privateKey);

        try {
            this.data = Utils.toBase64(genesis);
        } catch (IOException e) {
            this.data = "";
            System.getLogger(BlockPOS.class.getName())
                    .log(System.Logger.Level.ERROR, "Erro ao serializar génesis", e);
        }

        this.signature = Security.sign((data + validator).getBytes(), privateKey);
        this.myHash = calcHash(prevHash + data + validator + signature);
    }

    /**
     * Cria um novo bloco POS com validador selecionado automaticamente.
     *
     * @param bc a blockchain atual
     * @param data dados a guardar no bloco (transação em Base64)
     * @param password password do validador para assinar
     */
    public BlockPOS(BlockChain bc, String data, String password) {
        super(bc.getChain().get(bc.getChain().size() - 1).getMyHash(), data);

        this.validator = POS.selectValidator(bc);

        PrivateKey privateKey;

        try {
            privateKey = Security.loadPrivateKey(carteiradigital.model.wallet.User.resolveKeyPath(validator + ".priv"), password.toCharArray());
        } catch (Exception ex) {
            this.validator = "SYSTEM";
            privateKey = Security.loadPrivateKey(carteiradigital.model.wallet.User.resolveKeyPath("SYSTEM.priv"), "123qwe".toCharArray());
        }

        this.signature = Security.sign((data + validator).getBytes(), privateKey);
        this.myHash = calcHash(prevHash + data + validator + signature);
    }

    /**
     * Verifica se o bloco é válido — confirma assinatura e hash.
     *
     * @return true se válido, false se corrompido
     */
    @Override
    public boolean isValid() {
        PublicKey pubKey = Security.loadPublicKey(carteiradigital.model.wallet.User.resolveKeyPath(validator + ".pub"));
        boolean signValid = Security.verify((data + validator).getBytes(), signature, pubKey);
        boolean hashValid = calcHash(prevHash + data + validator + signature).equals(myHash);
        return signValid && hashValid;
    }

    // Getters
    public String getValidator() {
        return this.validator;
    }

    public String getSignature() {
        return this.signature;
    }

    @Override
    public String toString() {
        String trueData = data;
        try {
            Transaction t = Utils.fromBase64(data);
            trueData = t.toString();
        } catch (Exception e) {
            // não é uma transação
        }
        return String.format("[POS] Validador: %-10s | Dados: %-30s | Válido: %b",
                cut(validator, 10), cut(trueData, 30), isValid());
    }

    private static final long serialVersionUID = 202605190005L;
}
