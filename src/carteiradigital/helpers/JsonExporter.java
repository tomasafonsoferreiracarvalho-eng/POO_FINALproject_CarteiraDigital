//=============================================================================
//::     Pedro Lopes — Nº27228
//::     Tomás Carvalho — Nº28175
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R
//::     Escola Superior de Tecnologia de Tomar
//::     (c) 2026
//=============================================================================
package carteiradigital.helpers;

import carteiradigital.model.blockchain.Block;
import carteiradigital.model.blockchain.BlockChain;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Exporta a blockchain completa para um ficheiro JSON.
 *
 * JSON (JavaScript Object Notation) é um formato de texto legível por humanos
 * usado para representar dados estruturados. O JSON é construído manualmente
 * com {@link StringBuilder} — sem bibliotecas externas.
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
public class JsonExporter {

    /**
     * Exporta todos os blocos da blockchain para um ficheiro JSON.
     *
     * O ficheiro é criado (ou sobrescrito se já existir) no caminho indicado.
     * Cada bloco é exportado com: índice, hash anterior, dados, hash e
     * validade.
     *
     *
     * @param blockchain a blockchain a exportar
     * @param filePath caminho do ficheiro de saída (ex: "blockchain.json")
     * @throws IOException se não for possível escrever o ficheiro
     */
    public static void export(BlockChain blockchain, String filePath) throws IOException {
        ArrayList<Block> chain = blockchain.getChain();
        StringBuilder json = new StringBuilder();
        json.append("{\n  \"blockchain\": [\n");

        for (int i = 0; i < chain.size(); i++) {
            Block block = chain.get(i);
            json.append("    {\n");
            json.append("      \"index\": ").append(i).append(",\n");
            json.append("      \"prevHash\": \"").append(escapeJson(block.getPrevHash())).append("\",\n");
            json.append("      \"data\": \"").append(escapeJson(block.getData())).append("\",\n");
            json.append("      \"hash\": \"").append(escapeJson(block.getMyHash())).append("\",\n");
            json.append("      \"valid\": ").append(block.isValid()).append("\n");
            json.append("    }");
            if (i < chain.size() - 1) {
                json.append(",");
            }
            json.append("\n");
        }

        json.append("  ]\n}\n");

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.print(json.toString());
        }
    }

    /**
     * Escapa caracteres especiais para produzir JSON válido.
     *
     * Substitui caracteres que têm significado especial em JSON: barras
     * invertidas, aspas, newlines, carriage returns e tabs.
     *
     *
     * @param text texto a escapar
     * @return texto com os caracteres especiais escapados, ou "" se null
     */
    private static String escapeJson(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Construtor privado — impede a criação de instâncias desta classe
     * utilitária.
     */
    private JsonExporter() {
    }
}
