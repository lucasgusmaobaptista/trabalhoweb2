<%@ include file="cabecalho.jspf" %>
<section>
<h2>Painel de Análise — <c:out value="${sessionScope.servidorNome}"/></h2>
<p>
<strong>Perfil Ativo:</strong> <span class="badge"><c:out
value="${perfil.descricao}"/></span>
<span class="muted"> • Mandato vigente desde <c:out
value="${mandato.dataInicio}"/></span>
</p>
<%-- Barra de busca global exclusiva para o Secretário (e útil ao Coordenador) --%>
<c:if test="${perfil.name() == 'SECRETARIO' || perfil.name() == 'COORDENADOR'}">
<form method="get" action="${pageContext.request.contextPath}/comissao"
style="margin-top:.75rem;">
<label for="busca">Pesquisar Discente (Nome ou Matrícula)</label>
<div style="display:flex; gap:.5rem; flex-wrap:wrap;">
<input id="busca" type="text" name="busca" value="<c:out value='${termoBusca}'/>"
placeholder="Digite nome ou matrícula (deixe vazio para listar todas)">
<button type="submit">Pesquisar</button>
</div>
</form>
</c:if>
</section>
<c:if test="${empty solicitacoes}">
<section><p>Nenhuma solicitação encontrada para este perfil/filtro.</p></section>
</c:if>
<c:forEach var="s" items="${solicitacoes}">
<article>
<div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap;">
<h3 style="margin:0;"><c:out value="${s.tituloDocumento}"/></h3>
<span class="badge badge-${s.status.name()}"><c:out
value="${s.status.descricao}"/></span>
</div>
<p>
<strong>Discente:</strong> <c:out value="${s.discente.nomeCompleto}"/> (<c:out
value="${s.discente.matricula}"/>) •
<strong>Comissão:</strong> <c:out value="${s.comissaoDestino.descricao}"/> •
<strong>Horas pretendidas:</strong> <c:out value="${s.horasPretendidas}"/>h
<c:if test="${not empty s.caminhoArquivoComprovante}">
<a href="${pageContext.request.contextPath}/comprovante?solicitacaoId=${s.id}" target="_blank">Abrir Comprovante</a>
</c:if>
</p>
<c:if test="${not empty s.observacaoDiscente}">
<p class="muted"><strong>Observação do Discente:</strong> <c:out
value="${s.observacaoDiscente}"/></p>
</c:if>
<%-- ALERTA AUTOMÁTICO DE DUPLICIDADE CRUZADA ENTRE COMISSÕES --%>
<c:set var="duplicadas" value="${duplicidadesMap[s.id]}"/>
<c:if test="${not empty duplicadas}">
<div class="alerta-duplicidade">
<strong>Alerta de Possível Duplicidade Cruzada!</strong>
<p style="margin:.3rem 0;">Este discente possui outro(s) registro(s) semelhante(s) no
sistema:</p>
<ul>
<c:forEach var="dup" items="${duplicadas}">
<li>
<strong><c:out value="${dup.tituloDocumento}"/></strong>
[<c:out value="${dup.comissaoDestino.descricao}"/> • <c:out
value="${dup.horasPretendidas}"/>h • Status: <c:out value="${dup.status.descricao}"/>]
<c:if test="${not empty dup.ultimoParecer}">
— Último parecer: <strong><c:out
value="${dup.ultimoParecer.horasAprovadas}"/>h aprovadas</strong>
por <c:out value="${dup.ultimoParecer.nomeAvaliador}"/> (<c:out
value="${dup.ultimoParecer.perfilNoMomento.descricao}"/>)
<c:if test="${not empty dup.ultimoParecer.observacaoPublica}">
— "<em><c:out value="${dup.ultimoParecer.observacaoPublica}"/></em>"
</c:if>
</c:if>
</li>
</c:forEach>
</ul>
</div>
</c:if>
<%-- Pareceres já registrados (visão completa: Público + Administrativo) --%>
<c:if test="${not empty s.pareceres}">
<h4>Histórico de Pareceres</h4>
<c:forEach var="p" items="${s.pareceres}">
<div class="box-parecer">
<strong><c:out value="${p.tipo}"/></strong> por <strong><c:out
value="${p.nomeAvaliador}"/></strong>
(<c:out value="${p.perfilNoMomento.descricao}"/>) —
<strong><c:out value="${p.horasAprovadas}"/>h aprovadas</strong>
<c:if test="${not empty p.observacaoPublica}">
<p style="margin:.3rem 0 0;"><strong>Parecer Público:</strong> <c:out
value="${p.observacaoPublica}"/></p>
</c:if>
<c:if test="${not empty p.observacaoAdministrativa}">
<div class="box-admin">
<strong>Observação Administrativa (Restrita):</strong> <c:out
value="${p.observacaoAdministrativa}"/>
</div>
</c:if>
</div>
</c:forEach>
</c:if>
<%-- Formulário de Análise e Parecer (apenas quem pode avaliar e quando estiver em análise;
Secretário nunca vê) --%>
<c:set var="podeAvaliarEsteItem"
value="${perfil.podeAvaliar(s.comissaoDestino) && s.status.emAnalise() &&
(s.status.name() != 'RECURSO_COLEGIADO' || perfil.name() == 'COORDENADOR')}"/>
<c:if test="${podeAvaliarEsteItem}">
<form method="post" action="${pageContext.request.contextPath}/comissao/parecer"
style="margin-top:.85rem; padding-top:.75rem; border-top:1px dashed #d1d5db;">
<input type="hidden" name="solicitacaoId" value="${s.id}">
<label for="titulo-${s.id}">Nome do Documento (edite caso haja divergência com o
comprovante)</label>
<input id="titulo-${s.id}" type="text" name="tituloDocumentoEditado" maxlength="240"
value="<c:out value='${s.tituloDocumento}'/>">
<label for="horas-${s.id}">Horas Aprovadas (0 a ${s.horasPretendidas}) *</label>
<input id="horas-${s.id}" type="number" name="horasAprovadas" min="0"
max="${s.horasPretendidas}" required>
<label for="pub-${s.id}">Observação do Parecer (Pública — visível ao discente e
comissões)</label>
<textarea id="pub-${s.id}" name="observacaoPublica" maxlength="2000"></textarea>
<label for="adm-${s.id}">Observação Administrativa (Privada — visível apenas para
Comissões, Coordenação e Secretaria)</label>
<textarea id="adm-${s.id}" name="observacaoAdministrativa"
maxlength="2000"></textarea>
<button type="submit" class="ok">Registrar Parecer</button>
</form>
</c:if>
<%-- Prerrogativas exclusivas do COORDENADOR: Restaurar CANCELADA ou
Cancelar Administrativamente --%>
<c:if test="${perfil.name() == 'COORDENADOR'}">
<div style="margin-top:.75rem;">
<c:if test="${s.status.name() == 'CANCELADA'}">
<form method="post"
action="${pageContext.request.contextPath}/comissao/parecer" style="display:inline;">
<input type="hidden" name="solicitacaoId" value="${s.id}">
<input type="hidden" name="acao" value="restaurar">
<button type="submit" class="warn">
Restaurar para Status Anterior (<c:out
value="${s.statusAnteriorAoCancelamento.descricao}"/>)
</button>
</form>
</c:if>
<c:if test="${s.status.name() != 'CANCELADA' && s.status.name() != 'CRIADA'}">
<details>
<summary style="color:#b91c1c;">Cancelamento Administrativo
(Coordenação)</summary>
<form method="post"
action="${pageContext.request.contextPath}/comissao/parecer">
<input type="hidden" name="solicitacaoId" value="${s.id}">
<input type="hidden" name="acao" value="cancelar-admin">
<label>Motivo do Cancelamento Administrativo *</label>
<input type="text" name="motivoCancelamento" maxlength="500" required>
<button type="submit" class="danger">Confirmar Cancelamento</button>
</form>
</details>
</c:if>
</div>
</c:if>
<details>
<summary>Trilha de Auditoria (<c:out value="${s.historico.size()}"/> eventos)</summary>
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
