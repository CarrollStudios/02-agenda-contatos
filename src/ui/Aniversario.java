package ui;

import java.time.LocalDate;

/**
 * Aniversario: ajudante do front-end para mostrar e ler o aniversario.
 *
 * Na tela, o aniversario aparece so com dia e mes ("05/03").
 * No back-end (classe Contato), ele e guardado como uma data (LocalDate),
 * porque o MySQL guarda datas completas. Como a pessoa nao digita o ano,
 * usamos o ano 2000 so para completar a data (o ano nunca aparece na tela).
 */
public class Aniversario {

    private static final int ANO_PADRAO = 2000; // ano bissexto: aceita 29/02

    // Data -> texto da tela ("05/03"). Sem data: texto vazio.
    public static String paraTexto(LocalDate data) {
        if (data == null) {
            return "";
        }
        return String.format("%02d/%02d", data.getDayOfMonth(), data.getMonthValue());
    }

    // Texto da tela ("05/03") -> data. Campo vazio ou invalido: sem data (null).
    public static LocalDate deTexto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        String[] partes = texto.trim().split("\\D+");
        try {
            int dia = Integer.parseInt(partes[0]);
            int mes = Integer.parseInt(partes[1]);
            return LocalDate.of(ANO_PADRAO, mes, dia);
        } catch (RuntimeException e) {
            return null; // data impossivel (ex.: 31/02): fica sem aniversario
        }
    }

    // Evita mostrar "null" na tela quando o banco devolve um campo vazio
    public static String semNulo(String texto) {
        return texto == null ? "" : texto;
    }
}
