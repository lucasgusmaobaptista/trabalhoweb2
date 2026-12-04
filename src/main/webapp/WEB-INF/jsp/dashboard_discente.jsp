<%@ include file="cabecalho.jspf" %>
<section>
  <h2>Olá, <c:out value="${discente.nomeCompleto}"/> (Matrícula: <c:out value="${discente.matricula}"/>)</h2>
  <p class="muted">Sessão configurada para encerrar automaticamente após 2 minutos de inatividade.</p>

  <div class="resumo-grid">
    <div class="resumo-item">
      <div class="muted">Total Geral Homologado</div>
      <strong style="font-size: 1.4rem;"><c:out value="${totalHorasAprovadas}"/> h</strong>
    </div>
    <c:forEach var="entry" items="${horasPorCategoria}">
      <div class="resumo-item">
        <div class="muted"><c:out value="${entry.key.descricao}"/></div>
        <strong style="font-size: 1.2rem;"><c:out value="${entry.value}"/> h</strong>
      </div>
    </c:forEach>
  </div>

  <a href="${pageContext.request.contextPath}/discente/solicitacoes/nova">
    <button type="button">+ Nova Solicitação de Horas</button>
  </a>
</section>

<c:if test="${empty solicitacoes}">
  <section><p>Você ainda não possui solicitações cadastradas.</p></section>
</c:if>

<c:forEach var="s" items="${solicitacoes}">
  <article>
    <div style="display: flex; justify-content:space-between; align-items:center; flex-wrap:wrap;">
      <h3 style="margin:0;"><c:out value="${s.tituloDocumento}"/></h3>
      <span class="badge badge-${s.status.name()}"><c:out value="${s.status.descricao}"/></span>
    </div>

    <p>
      <strong>Comissão:</strong> <c:out value="${s.comissaoDestino.descricao}"/> •
      <strong>Horas pretendidas:</strong> <c:out value="${s.horasPretendidas}"/>h
      <c:if test="${not empty s.caminhoArquivoComprovante}">
       <a href="${pageContext.request.contextPath}/comprovante?solicitacaoId=${s.id}" target="_blank">Visualizar Comprovante</a>
      </c:if>
    </p>

    <c:if test="${not empty s.observacaoDiscente}">
      <p class="muted"><strong>Sua observação:</strong> <c:out value="${s.observacaoDiscente}"/></p>
    </c:if>

    <%-- Pareceres Públicos (Observação Administrativa NUNCA é exibida ao discente) --%>
    <c:if test="${not empty s.pareceres}">
      <h4>Pareceres Emitidos</h4>
      <c:forEach var="p" items="${s.pareceres}">
        <div class="box-parecer">
          <strong><c:out value="${p.tipo}"/></strong> —
          Horas aprovadas: <strong><c:out value="${p.horasAprovadas}"/>h</strong>
          <span class="muted">(<c:out value="${p.perfilNoMomento.descricao}"/>)</span>
          <c:if test="${not empty p.observacaoPublica}">
            <p style="margin:.35rem 0 0;"><strong>Parecer:</strong> <c:out value="${p.observacaoPublica}"/></p>
          </c:if>
        </div>
      </c:forEach>
    </c:if>

    <%-- Operações permitidas por estado --%>
    <div style="margin-top:.75rem;">
      <c:if test="${s.status.name() == 'CRIADA'}">
        <a href="${pageContext.request.contextPath}/discente/solicitacoes/nova?editarId=${s.id}">
		<button type="button" class="sec">Alterar Rascunho</button>
        </a>
        <form method="post" action="${pageContext.request.contextPath}/discente/solicitacoes/acao" style="display:inline;">
          <input type="hidden" name="solicitacaoId" value="${s.id}">
          <input type="hidden" name="acao" value="enviar">
          <button type="submit" class="ok">Enviar para Comissão</button>
        </form>
        <form method="post" action="${pageContext.request.contextPath}/discente/solicitacoes/acao" style="display:inline;"
              onsubmit="return confirm('Excluir definitivamente este rascunho?');">
          <input type="hidden" name="solicitacaoId" value="${s.id}">
          <input type="hidden" name="acao" value="excluir">
          <button type="submit" class="danger">Excluir Rascunho</button>
        </form>
      </c:if>

      <c:if test="${s.status.name() == 'AVALIADA'}">
        <form method="post" action="${pageContext.request.contextPath}/discente/solicitacoes/acao" style="display:inline;">
          <input type="hidden" name="solicitacaoId" value="${s.id}">
          <input type="hidden" name="acao" value="aceitar">
          <button type="submit" class="ok">Aceitar Parecer (Concluir)</button>
        </form>
        <details>
          <summary>Discordar e Abrir Recurso para a Comissão</summary>
          <form method="post" action="${pageContext.request.contextPath}/discente/solicitacoes/acao">
            <input type="hidden" name="solicitacaoId" value="${s.id}">
            <input type="hidden" name="acao" value="recurso">
            <label>Justificativa do Recurso *</label>
            <textarea name="justificativa" maxlength="1800" required></textarea>
            <button type="submit" class="warn">Enviar Recurso</button>
          </form>
        </details>
      </c:if>

      <c:if test="${s.status.name() == 'AVALIADA_APOS_RECURSO'}">
        <form method="post" action="${pageContext.request.contextPath}/discente/solicitacoes/acao" style="display:inline;">
          <input type="hidden" name="solicitacaoId" value="${s.id}">
          <input type="hidden" name="acao" value="aceitar">
          <button type="submit" class="ok">Aceitar Parecer do Recurso (Concluir)</button>
        </form>
        <details>
          <summary>Acionar Recurso Colegiado (Instância Final)</summary>
          <form method="post" action="${pageContext.request.contextPath}/discente/solicitacoes/acao">
            <input type="hidden" name="solicitacaoId" value="${s.id}">
            <input type="hidden" name="acao" value="recurso-colegiado">
            <label>Justificativa ao Colegiado *</label>
            <textarea name="justificativa" maxlength="1800" required></textarea>
            <button type="submit" class="warn">Enviar ao Colegiado</button>
          </form>
        </details>
      </c:if>

      <c:if test="${s.status.name() != 'CONCLUIDO' && s.status.name() != 'CANCELADA'}">
        <form method="post" action="${pageContext.request.contextPath}/discente/solicitacoes/acao" style="display:inline;"
              onsubmit="return confirm('Deseja cancelar esta solicitação?');">
          <input type="hidden" name="solicitacaoId" value="${s.id}">
          <input type="hidden" name="acao" value="cancelar">
          <button type="submit" class="danger">Cancelar Solicitação</button>
        </form>
      </c:if>
    </div>

    <details>
      <summary>Histórico de Tramitação (<c:out value="${s.historico.size()}"/> registros)</summary>
      <ul>
        <c:forEach var="h" items="${s.historico}">
          <li class="muted"><c:out value="${h}"/></li>
        </c:forEach>
      </ul>
    </details>
  </article>
</c:forEach>
</main>
</body>
</html>
