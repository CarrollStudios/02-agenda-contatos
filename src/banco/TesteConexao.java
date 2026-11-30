
package banco;

import java.util.Scanner;

public class TesteConexao {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== VERIFICAÇÃO DO MYSQL =====");

        InicializadorBanco.verificarVersaoMySQL();

        System.out.println("\n===== VERIFICAÇÃO DO BANCO =====");

        boolean autorizarBanco = true;

        if (!InicializadorBanco.verificarBanco()) {

            System.out.print(
                "O banco agenda_contatos não existe. Deseja criá-lo? (S/N): "
            );

            String resposta = sc.nextLine();
            autorizarBanco = resposta.trim().equalsIgnoreCase("S");
        }

        if (!autorizarBanco) {
            System.out.println("Criação do banco cancelada.");
            sc.close();
            return;
        }

        if (!InicializadorBanco.prepararBanco(true)) {
            System.out.println("Não foi possível preparar o banco.");
            sc.close();
            return;
        }

        System.out.println("\n===== VERIFICAÇÃO DA TABELA =====");

        boolean autorizarTabela = true;

        if (!InicializadorBanco.verificarTabela()) {

            System.out.print(
                "A tabela contato não existe. Deseja criá-la? (S/N): "
            );

            String resposta = sc.nextLine();
            autorizarTabela = resposta.trim().equalsIgnoreCase("S");
        }

        if (!autorizarTabela) {
            System.out.println("Criação da tabela cancelada.");
            sc.close();
            return;
        }

        if (InicializadorBanco.prepararTabela(true)) {
            System.out.println("\nBanco e tabela preparados com sucesso!");
        } else {
            System.out.println("\nNão foi possível preparar a tabela.");
        }

        sc.close();
    }
}
