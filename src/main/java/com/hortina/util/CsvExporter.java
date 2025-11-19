package com.hortina.util;

import com.hortina.model.Usuario;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvExporter {

    public static void exportUsuariosToCsv(List<Usuario> usuarios, File file) {
        try (FileWriter fw = new FileWriter(file)) {
            fw.append("id,nombre,email\n");
            for (Usuario u : usuarios) {
                fw.append(u.getId() == null ? "" : u.getId().toString()).append(",");
                fw.append(escape(u.getNombre())).append(",");
                fw.append(escape(u.getEmail())).append("\n");
            }
            fw.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replaceAll("\"", "\"\"");
    }
}

