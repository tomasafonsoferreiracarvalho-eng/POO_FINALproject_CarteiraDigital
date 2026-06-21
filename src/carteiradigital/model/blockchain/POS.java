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

import carteiradigital.model.wallet.Transaction;
import carteiradigital.helpers.Utils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class POS {

    /**
     * Seleciona o validador para o próximo bloco com base em toda a blockchain.
     *
     * @param bc a blockchain atual
     * @return nome do utilizador selecionado como validador
     */
    public static String selectValidator(BlockChain bc) {
        return selectValidator(bc, bc.getChain().size());
    }

    /**
     * Seleciona o validador considerando apenas os primeiros N blocos.
     *
     * @param bc a blockchain
     * @param lastBlock número de blocos a considerar
     * @return nome do validador selecionado
     */
    public static String selectValidator(BlockChain bc, int lastBlock) {
        // calcula os saldos de todos os utilizadores
        Map<String, Double> stake = getStake(bc, lastBlock);
        List<String> users = new ArrayList<>(stake.keySet());
        List<Double> values = new ArrayList<>(stake.values());
        if (users.isEmpty()) {
            return "SYSTEM";
        }

        // calcula o total dos saldos positivos
        double total = 0;
        for (double d : values) {
            if (d > 0) {
                total += d;
            }
        }
        if (total <= 0) {
            return "SYSTEM";
        }

        // número aleatório verificável baseado no hash do último bloco
        byte[] lastHash = bc.getChain().get(bc.getChain().size() - 1).getMyHash().getBytes();
        double rnd = Validator.getVerifiableRandom(lastHash) * total;

        // escolhe o validador proporcionalmente ao saldo
        double acum = 0;
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) > 0) {
                acum += values.get(i);
                if (acum > rnd) {
                    return users.get(i);
                }
            }
        }
        return users.get(users.size() - 1);
    }

    /**
     * Calcula o saldo de cada utilizador percorrendo os blocos da blockchain.
     *
     * @param bc a blockchain
     * @param numberOfBlocks número de blocos a considerar
     * @return mapa utilizador → saldo
     */
    public static Map<String, Double> getStake(BlockChain bc, int numberOfBlocks) {
        HashMap<String, Double> balance = new HashMap<>();
        ArrayList<Block> chain = bc.getChain();

        for (int i = 0; i < numberOfBlocks; i++) {
            try {
                Block b = chain.get(i);
                Transaction t = Utils.fromBase64(b.getData());
                String from = t.getSource();
                String to = t.getDestination();
                double value = t.getValue();

                // debita a origem
                balance.put(from, balance.getOrDefault(from, 0.0) - value);
                // credita o destino
                balance.put(to, balance.getOrDefault(to, 0.0) + value);

            } catch (Exception e) {
                // bloco não é uma transação — ignora
            }
        }
        return balance;
    }

    private static final long serialVersionUID = 202605190004L;

    private POS() {
    }
}
