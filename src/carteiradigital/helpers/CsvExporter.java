//=============================================================================
//::     Pedro Lopes — Nº27228
//::     Tomás Carvalho — Nº28175
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R
//::     Escola Superior de Tecnologia de Tomar
//::     (c) 2026
//=============================================================================
package carteiradigital.helpers;

import carteiradigital.model.wallet.Transaction;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Exporta o histórico de transações para um ficheiro CSV.
 *
 * CSV (Comma-Separated Values) é um formato de texto simples onde cada linha
 * representa um registo e os campos são separados por vírgulas. O ficheiro
 * gerado pode ser aberto diretamente no Microsoft Excel ou Google Sheets.
 *
 *
 * Esta classe só tem métodos estáticos — não faz sentido criar objetos dela. O
 * construtor é privado para impedir a criação de instâncias.
 *
 *
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.0
 */
public class CsvExporter {

    /**
     * Cabeçalho do ficheiro CSV com os nomes das colunas.
     */
    private static final String CSV_HEADER
            = "Origem,Carteira Origem,Destino,Carteira Destino,Valor,Moeda,Válida";

    /**
     * Exporta uma lista de transações para um ficheiro CSV.
     *
     * O ficheiro é criado (ou sobrescrito se já existir) no caminho indicado.
     * Cada transação ocupa uma linha no ficheiro.
     *
     *
     * @param transactions lista de transações a exportar
     * @param filePath caminho do ficheiro de saída (ex: "transacoes.csv")
     * @throws IOException se não for possível escrever o ficheiro
     */
    public static void export(List<Transaction> transactions, String filePath)
            throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println(CSV_HEADER);
            for (Transaction t : transactions) {
                String line = String.format("%s,%s,%s,%s,%.8f,%s,%s",
                        t.getSource(),
                        t.getSourceWalletId(),
                        t.getDestination(),
                        t.getDestinationWalletId(),
                        t.getValue(),
                        t.getCryptoSymbol(),
                        t.validate()
                );
                writer.println(line);
            }
        }
    }

    /**
     * Construtor privado — impede a criação de instâncias desta classe
     * utilitária.
     */
    private CsvExporter() {
    }
}
