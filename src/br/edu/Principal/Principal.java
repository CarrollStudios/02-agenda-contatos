package br.edu.principal;

import java.util.Scanner;

import br.edu.controle.AgendaController;
import br.edu.dao.ContatoDAO;
import br.edu.visao.AgendaView;

public class Principal {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        AgendaView view = new AgendaView(sc);

        // DAO dela, sem alterações (o construtor dele já abre a conexão)
        ContatoDAO dao = new ContatoDAO();

        // Controller agora recebe também o login do dono da agenda
        AgendaController controller = new AgendaController(dao, "adm");

        view.setController(controller);
        view.iniciar();

        // Ao sair do menu, fecha a conexão
        controller.encerrar();
        sc.close();
    }
}

