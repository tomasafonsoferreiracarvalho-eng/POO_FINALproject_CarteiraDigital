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

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.security.MessageDigest;

public class Validator {

    /**
     * Seleciona um índice aleatório proporcional ao stake de cada participante.
     *
     * @param stake array com o saldo de cada participante
     * @return índice do validador selecionado
     */
    public static int select(double[] stake) {
        double total = 0;
        for (double d : stake) {
            if (d > 0) {
                total += d;
            }
        }
        double rnd = Math.random() * total;
        double acum = 0;
        for (int i = 0; i < stake.length; i++) {
            if (stake[i] > 0) {
                acum += stake[i];
                if (acum > rnd) {
                    return i;
                }
            }
        }
        return stake.length - 1;
    }

    /**
     * Seleciona um índice aleatório proporcional ao stake, usando seed
     * determinística.
     *
     * @param stake array com o saldo de cada participante
     * @param seed semente para gerar o número aleatório (hash do último bloco)
     * @return índice do validador selecionado
     */
    public static int select(double[] stake, byte[] seed) {
        double total = 0;
        for (double d : stake) {
            if (d > 0) {
                total += d;
            }
        }
        double rnd = getVerifiableRandom(seed) * total;
        double acum = 0;
        for (int i = 0; i < stake.length; i++) {
            if (stake[i] > 0) {
                acum += stake[i];
                if (acum > rnd) {
                    return i;
                }
            }
        }
        return stake.length - 1;
    }

    /**
     * Gera um número aleatório verificável usando SHA-256. Determinístico — a
     * mesma seed produz sempre o mesmo resultado.
     *
     * @param seed semente (normalmente o hash do último bloco)
     * @return número aleatório no intervalo [0.0, 1.0[
     */
    public static double getVerifiableRandom(byte[] seed) {
        try {
            MessageDigest hasher = MessageDigest.getInstance("SHA-256");
            byte[] hash = hasher.digest(seed);
            long num64 = ByteBuffer.wrap(hash, 0, 8).getLong() & Long.MAX_VALUE;
            return (double) num64 / Long.MAX_VALUE;
        } catch (Exception ex) {
            System.getLogger(Validator.class.getName())
                    .log(System.Logger.Level.ERROR, "Erro no getVerifiableRandom", ex);
            return Math.random();
        }
    }

    private static final long serialVersionUID = 202605190003L;

    private Validator() {
    }
}
