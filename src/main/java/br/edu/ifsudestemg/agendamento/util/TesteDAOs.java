package br.edu.ifsudestemg.agendamento.util;

import br.edu.ifsudestemg.agendamento.dao.*;
import br.edu.ifsudestemg.agendamento.dao.impl.*;
import br.edu.ifsudestemg.agendamento.model.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.security.SecureRandom;

public class TesteDAOs {
    private static final String SENHA = "Teste#2026";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static void main(String[] args) throws Exception {
        UsuarioDAO usuarios = new UsuarioDAOJDBC();
        EspacoDAO espacos = new EspacoDAOJDBC(usuarios);
        AulaDAO aulas = new AulaDAOJDBC(espacos, usuarios);
        AgendamentoDAO agendamentos = new AgendamentoDAOJDBC(aulas, usuarios);
        String sufixo = UUID.randomUUID().toString().substring(0, 12);
        List<Usuario> pessoas = new ArrayList<>();
        List<Espaco> locais = new ArrayList<>();
        List<AulaOficina> oficinas = new ArrayList<>();
        List<Agendamento> inscricoes = new ArrayList<>();
        try {
            Proprietario dono = new Proprietario("Proprietario Teste", "dono-" + sufixo + "@example.com", SENHA, cpf(), "pix-" + sufixo);
            Instrutor instrutor = new Instrutor("Instrutor Teste", "instrutor-" + sufixo + "@example.com", SENHA, cpf(), "Programação");
            Aluno aluno = new Aluno("Aluno Teste", "aluno-" + sufixo + "@example.com", SENHA, cpf(), "MAT-" + sufixo);
            Aluno outro = new Aluno("Outro Aluno", "outro-" + sufixo + "@example.com", SENHA, cpf(), "MAT2-" + sufixo);
            for (Usuario u : List.of(dono, instrutor, aluno, outro)) {
                pessoas.add(u);
                usuarios.inserir(u);
                Usuario lido = usuarios.buscarPorId(u.getId()).orElseThrow();
                verificar(lido.getClass() == u.getClass() && lido.getSenha() == null, "Mapeamento ou proteção da senha");
                try (var c = ConnectionFactory.getConnection();
                     var stmt = c.prepareStatement("SELECT senha FROM usuarios WHERE id=?")) {
                    stmt.setLong(1, u.getId());
                    try (var rs = stmt.executeQuery()) {
                        verificar(rs.next() && rs.getString(1).startsWith("p1$600000$") && !SENHA.equals(rs.getString(1)), "Hash armazenado");
                    }
                }
                verificar(usuarios.buscarPorEmailESenha(u.getEmail(), SENHA).orElseThrow().getId().equals(u.getId()), "Login correto");
                verificar(usuarios.buscarPorEmailESenha(u.getEmail(), "errada").isEmpty(), "Senha incorreta");
                lido.setNome(u.getNome() + " Atualizado");
                usuarios.atualizar(lido);
                verificar(usuarios.buscarPorId(u.getId()).orElseThrow().getNome().endsWith("Atualizado"), "Atualização de usuário");
                verificar(usuarios.buscarPorEmailESenha(u.getEmail(), SENHA).isPresent(), "Preservação da senha");
            }
            verificar(usuarios.listarTodos().stream().anyMatch(u -> aluno.getId().equals(u.getId())), "Listagem de usuários");
            verificar(usuarios.buscarPorEmailESenha("ausente-" + sufixo + "@example.com", SENHA).isEmpty(), "Email inexistente");
            System.out.println("USUARIOS E LOGIN DOS TRES PERFIS: OK");

            Endereco endereco = new Endereco("Rua de Teste", "10", "Centro", "Muriaé", "MG", "36880-000");
            Espaco sala = new Espaco("Sala Teste " + sufixo, TipoEspaco.SALA_AULA, 10, BigDecimal.TEN, endereco, dono);
            locais.add(sala);
            espacos.inserir(sala);
            Espaco salaLida = espacos.buscarPorId(sala.getId()).orElseThrow();
            verificar(salaLida.getProprietario().getId().equals(dono.getId()), "Proprietário da sala");
            salaLida.setDescricao("Descrição atualizada");
            espacos.atualizar(salaLida);
            verificar("Descrição atualizada".equals(espacos.buscarPorId(sala.getId()).orElseThrow().getDescricao()), "Atualização de sala");
            verificar(espacos.listarTodos().stream().anyMatch(e -> sala.getId().equals(e.getId())), "Listagem de espaços");
            verificar(espacos.listarPorProprietario(dono.getId()).stream().anyMatch(e -> sala.getId().equals(e.getId())), "Filtro por proprietário");
            System.out.println("ESPACOS: OK");

            LocalDateTime inicio = LocalDateTime.now().plusDays(10).withNano(0);
            LocalDateTime fim = inicio.plusHours(2);
            AulaOficina aula = new AulaOficina("Oficina Teste " + sufixo, ModalidadeAula.PRATICA_OFICINA, inicio, fim, 1, BigDecimal.TEN, sala, instrutor);
            oficinas.add(aula);
            aulas.inserir(aula);
            AulaOficina lida = aulas.buscarPorId(aula.getId()).orElseThrow();
            verificar(lida.getEspaco().getId().equals(sala.getId()) && lida.getInstrutor().getId().equals(instrutor.getId()), "Mapeamento de aula");
            lida.setDescricao("Aula atualizada");
            aulas.atualizar(lida);
            verificar("Aula atualizada".equals(aulas.buscarPorId(aula.getId()).orElseThrow().getDescricao()), "Atualização de aula");
            verificar(aulas.listarTodas().stream().anyMatch(a -> aula.getId().equals(a.getId())), "Listagem de aulas");
            verificar(aulas.listarPorInstrutor(instrutor.getId()).stream().anyMatch(a -> aula.getId().equals(a.getId())), "Filtro por instrutor");
            verificar(aulas.filtrarPorModalidade(aula.getModalidade()).stream().anyMatch(a -> aula.getId().equals(a.getId())), "Filtro de modalidade");
            verificar(aulas.agruparPorModalidade().get(aula.getModalidade()).stream().anyMatch(a -> aula.getId().equals(a.getId())), "Agrupamento por modalidade");
            verificar(aulas.filtrarDisponiveisNoHorario(inicio, fim).stream().anyMatch(a -> aula.getId().equals(a.getId())), "Aula disponível");
            AulaOficina conflito = new AulaOficina("Conflito Teste", ModalidadeAula.TEORICA, inicio.plusMinutes(30), fim, 1, BigDecimal.ZERO, sala, instrutor);
            oficinas.add(conflito);
            esperarFalha(() -> aulas.inserir(conflito), "Conflito de horário");
            System.out.println("AULAS, FILTROS, AGRUPAMENTO E CONFLITO: OK");

            Agendamento g = new Agendamento(aula, aluno, BigDecimal.ZERO);
            inscricoes.add(g);
            agendamentos.inserir(g);
            Agendamento recuperado = agendamentos.buscarPorId(g.getId()).orElseThrow();
            verificar(recuperado.getAluno().getId().equals(aluno.getId()) && recuperado.getAulaOficina().getId().equals(aula.getId()), "Mapeamento de agendamento");
            recuperado.setStatus(StatusAgendamento.CONFIRMADO);
            agendamentos.atualizar(recuperado);
            verificar(agendamentos.buscarPorId(g.getId()).orElseThrow().getStatus() == StatusAgendamento.CONFIRMADO, "Atualização de agendamento");
            verificar(agendamentos.listarTodos().stream().anyMatch(a -> g.getId().equals(a.getId())), "Listagem de agendamentos");
            verificar(agendamentos.listarPorAluno(aluno.getId()).stream().anyMatch(a -> g.getId().equals(a.getId())), "Filtro por aluno");
            verificar(agendamentos.listarPorAula(aula.getId()).stream().anyMatch(a -> g.getId().equals(a.getId())), "Filtro por aula");
            Agendamento duplicado = new Agendamento(aula, aluno, BigDecimal.ZERO);
            inscricoes.add(duplicado);
            esperarFalha(() -> agendamentos.inserir(duplicado), "já possui inscrição");
            Agendamento excedente = new Agendamento(aula, outro, BigDecimal.ZERO);
            inscricoes.add(excedente);
            esperarFalha(() -> agendamentos.inserir(excedente), "Aula lotada");
            verificar(aulas.filtrarDisponiveisNoHorario(inicio, fim).stream().noneMatch(a -> aula.getId().equals(a.getId())), "Filtro de aula lotada");
            recuperado.setStatus(StatusAgendamento.CANCELADO);
            agendamentos.atualizar(recuperado);
            agendamentos.inserir(excedente);
            verificar(agendamentos.buscarPorId(excedente.getId()).isPresent(), "Vaga liberada após cancelamento");
            System.out.println("AGENDAMENTOS, DUPLICIDADE, VAGAS E CANCELAMENTO: OK");
        } finally {
            for (Agendamento g : inscricoes) if (g.getId() != null) agendamentos.deletarPorId(g.getId());
            for (AulaOficina a : oficinas) if (a.getId() != null) aulas.deletarPorId(a.getId());
            for (Espaco e : locais) if (e.getId() != null) espacos.deletarPorId(e.getId());
            for (Usuario u : pessoas) if (u.getId() != null) usuarios.deletarPorId(u.getId());
        }
        verificar(pessoas.stream().allMatch(u -> usuarios.buscarPorId(u.getId()).isEmpty()), "Exclusão de usuários");
        verificar(locais.stream().allMatch(e -> espacos.buscarPorId(e.getId()).isEmpty()), "Exclusão de espaços");
        verificar(oficinas.stream().filter(a -> a.getId() != null).allMatch(a -> aulas.buscarPorId(a.getId()).isEmpty()), "Exclusão de aulas");
        verificar(inscricoes.stream().filter(g -> g.getId() != null).allMatch(g -> agendamentos.buscarPorId(g.getId()).isEmpty()), "Exclusão de agendamentos");
        System.out.println("EXCLUSOES E LIMPEZA: OK");
        System.out.println("TESTE DOS QUATRO DAOS APROVADO.");
    }

    private static String cpf() {
        return String.format(java.util.Locale.ROOT, "%011d", RANDOM.nextLong(100_000_000_000L));
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) throw new AssertionError(descricao);
    }

    private static void esperarFalha(Runnable operacao, String descricao) {
        try {
            operacao.run();
        } catch (DAOException e) {
            if (e.getMessage().toLowerCase(java.util.Locale.ROOT).contains(descricao.toLowerCase(java.util.Locale.ROOT))) return;
            if ("Aula lotada".equals(descricao) && e.getCause() instanceof br.edu.ifsudestemg.agendamento.exception.CapacidadeExcedidaException) return;
            throw e;
        }
        throw new AssertionError("Falha esperada: " + descricao);
    }
}
