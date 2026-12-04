package br.ufrrj.sgha.dao;

import java.util.List;
import java.util.function.BiConsumer;

import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.enums.ComissaoDestino;
import br.ufrrj.sgha.model.enums.StatusSolicitacao;

public class SolicitacaoDAO extends DAOGenerico<Solicitacao> {

    public SolicitacaoDAO() {
        super(Solicitacao.class);
    }

    public Solicitacao buscarDetalhadaPorId(Long id) {
        return emAberto(em -> {
            List<Solicitacao> lista = em.createQuery(
                    "SELECT DISTINCT s FROM Solicitacao s "
                            + "JOIN FETCH s.discente "
                            + "LEFT JOIN FETCH s.pareceres "
                            + "WHERE s.id = :id",
                    Solicitacao.class)
                    .setParameter("id", id)
                    .getResultList();
            if (lista.isEmpty()) {
                return null;
            }
            Solicitacao s = lista.get(0);
            // Inicializa a lista de histórico enquanto a sessão JPA ainda está aberta
            s.getHistorico().size();
            return s;
        });
    }

    public List<Solicitacao> listarPorMatriculaDiscente(String matricula) {
        return emAberto(em -> {
            List<Solicitacao> lista = em.createQuery(
                    "SELECT DISTINCT s FROM Solicitacao s "
                            + "JOIN FETCH s.discente d "
                            + "LEFT JOIN FETCH s.pareceres "
                            + "WHERE d.matricula = :matricula "
                            + "ORDER BY s.dataCriacao DESC",
                    Solicitacao.class)
                    .setParameter("matricula", matricula)
                    .getResultList();
            lista.forEach(s -> s.getHistorico().size());
            return lista;
        });
    }

    public List<Solicitacao> listarTodasComDiscente() {
        return emAberto(em -> {
            List<Solicitacao> lista = em.createQuery(
                    "SELECT DISTINCT s FROM Solicitacao s "
                            + "JOIN FETCH s.discente "
                            + "LEFT JOIN FETCH s.pareceres "
                            + "ORDER BY s.dataCriacao DESC",
                    Solicitacao.class)
                    .getResultList();
            lista.forEach(s -> s.getHistorico().size());
            return lista;
        });
    }

    public List<Solicitacao> pesquisarPorNomeOuMatricula(String termo) {
        if (termo == null || termo.isBlank()) {
            return listarTodasComDiscente();
        }
        String filtro = "%" + termo.trim().toLowerCase() + "%";
        return emAberto(em -> {
            List<Solicitacao> lista = em.createQuery(
                    "SELECT DISTINCT s FROM Solicitacao s "
                            + "JOIN FETCH s.discente d "
                            + "LEFT JOIN FETCH s.pareceres "
                            + "WHERE LOWER(d.nomeCompleto) LIKE :filtro "
                            + "OR LOWER(d.matricula) LIKE :filtro "
                            + "ORDER BY s.dataCriacao DESC",
                    Solicitacao.class)
                    .setParameter("filtro", filtro)
                    .getResultList();
            lista.forEach(s -> s.getHistorico().size());
            return lista;
        });
    }

    public List<Solicitacao> listarFilaDaComissao(ComissaoDestino comissao) {
        return emAberto(em -> {
            List<Solicitacao> lista = em.createQuery(
                    "SELECT DISTINCT s FROM Solicitacao s "
                            + "JOIN FETCH s.discente "
                            + "LEFT JOIN FETCH s.pareceres "
                            + "WHERE s.comissaoDestino = :comissao "
                            + "AND s.status IN :status "
                            + "ORDER BY s.dataCriacao ASC",
                    Solicitacao.class)
                    .setParameter("comissao", comissao)
                    .setParameter("status", List.of(StatusSolicitacao.ENVIADA, StatusSolicitacao.RECURSO))
                    .getResultList();
            lista.forEach(s -> s.getHistorico().size());
            return lista;
        });
    }

    public List<Solicitacao> listarRecursosColegiados() {
        return emAberto(em -> {
            List<Solicitacao> lista = em.createQuery(
                    "SELECT DISTINCT s FROM Solicitacao s "
                            + "JOIN FETCH s.discente "
                            + "LEFT JOIN FETCH s.pareceres "
                            + "WHERE s.status = :status "
                            + "ORDER BY s.dataCriacao ASC",
                    Solicitacao.class)
                    .setParameter("status", StatusSolicitacao.RECURSO_COLEGIADO)
                    .getResultList();
            lista.forEach(s -> s.getHistorico().size());
            return lista;
        });
    }

    public List<Solicitacao> listarCanceladas() {
        return emAberto(em -> {
            List<Solicitacao> lista = em.createQuery(
                    "SELECT DISTINCT s FROM Solicitacao s "
                            + "JOIN FETCH s.discente "
                            + "LEFT JOIN FETCH s.pareceres "
                            + "WHERE s.status = :status "
                            + "ORDER BY s.dataCriacao DESC",
                    Solicitacao.class)
                    .setParameter("status", StatusSolicitacao.CANCELADA)
                    .getResultList();
            lista.forEach(s -> s.getHistorico().size());
            return lista;
        });
    }

    /** Cria no status CRIADA (rascunho editável/excluível apenas pelo discente). */
    public Long criarRascunho(Long discenteId, String titulo, String caminhoComprovante,
            ComissaoDestino comissao, int horas, String observacao) {
        return emTransacional(em -> {
            Discente discente = em.find(Discente.class, discenteId);
            if (discente == null) {
                throw new IllegalArgumentException("Discente não encontrado: " + discenteId);
            }
            Solicitacao solicitacao = discente.criarSolicitacao(
                    titulo, caminhoComprovante, comissao, horas, observacao);
            em.persist(solicitacao);
            return solicitacao.getId();
        });
    }

    public Long criarEEnviar(Long discenteId, String titulo, String caminhoComprovante,
            ComissaoDestino comissao, int horas, String observacao) {
        return emTransacional(em -> {
            Discente discente = em.find(Discente.class, discenteId);
            if (discente == null) {
                throw new IllegalArgumentException("Discente não encontrado: " + discenteId);
            }
            Solicitacao solicitacao = discente.criarSolicitacao(
                    titulo, caminhoComprovante, comissao, horas, observacao);
            solicitacao.enviar(discente);
            em.persist(solicitacao);
            return solicitacao.getId();
        });
    }

    public void operarComoDiscente(Long solicitacaoId, Long discenteId,
            BiConsumer<Solicitacao, Discente> operacao) {
        emTransacional(em -> {
            Solicitacao solicitacao = em.find(Solicitacao.class, solicitacaoId);
            Discente discente = em.find(Discente.class, discenteId);
            if (solicitacao == null || discente == null) {
                throw new IllegalArgumentException("Solicitação ou discente não encontrado.");
            }
            operacao.accept(solicitacao, discente);
            return null;
        });
    }

    public void operarComoMandato(Long solicitacaoId, Long mandatoId,
            BiConsumer<Solicitacao, Mandato> operacao) {
        emTransacional(em -> {
            Solicitacao solicitacao = em.find(Solicitacao.class, solicitacaoId);
            Mandato mandato = em.find(Mandato.class, mandatoId);
            if (solicitacao == null || mandato == null) {
                throw new IllegalArgumentException("Solicitação ou mandato não encontrado.");
            }
            operacao.accept(solicitacao, mandato);
            return null;
        });
    }

    /** Exclusão física protegida pela regra de domínio: somente solicitações ainda CRIADA. */
    public void excluirRascunho(Long id) {
        emTransacional(em -> {
            Solicitacao solicitacao = em.find(Solicitacao.class, id);
            if (solicitacao == null) {
                throw new IllegalArgumentException("Solicitação não encontrada: " + id);
            }
            solicitacao.validarExclusao();
            em.remove(solicitacao);
            return null;
        });
    }
}
