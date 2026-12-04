<%@ include file="cabecalho.jspf" %>
<section>
  <h2>
    <c:choose>
      <c:when test="${not empty solicitacaoEdicao}">Alterar Solicitação (Rascunho)</c:when>
      <c:otherwise>Nova Solicitação de Homologação de Horas</c:otherwise>
    </c:choose>
  </h2>

  <form method="post" action="${pageContext.request.contextPath}/discente/solicitacoes/nova" enctype="multipart/form-data">
    <c:if test="${not empty solicitacaoEdicao}">
      <input type="hidden" name="editarId" value="${solicitacaoEdicao.id}">
    </c:if>

    <label for="titulo">Título / Nome do Documento *</label>
    <input id="titulo" type="text" name="titulo" maxlength="240" required
           value="<c:out value='${solicitacaoEdicao.tituloDocumento}'/>">

    <label for="comissao">Comissão Destino *</label>
    <select id="comissao" name="comissao" required>
      <c:forEach var="c" items="${comissoes}">
        <option value="${c.name()}" <c:if test="${solicitacaoEdicao.comissaoDestino == c}">selected</c:if>>
          <c:out value="${c.descricao}"/>
        </option>
      </c:forEach>
    </select>

    <label for="horas">Horas Pretendidas *</label>
    <input id="horas" type="number" name="horas" min="1" required
           value="${not empty solicitacaoEdicao ? solicitacaoEdicao.horasPretendidas : ''}">

    <label for="observacao">Observação do Discente</label>
    <textarea id="observacao" name="observacao" maxlength="2000"><c:out value="${solicitacaoEdicao.observacaoDiscente}"/></textarea>

    <label for="comprovante">
      Comprovante (PDF, PNG ou JPEG - máx. 10 MB)
      <c:if test="${empty solicitacaoEdicao}">*</c:if>
      <c:if test="${not empty solicitacaoEdicao}">(deixe em branco para manter o arquivo atual)</c:if>
    </label>
    <input id="comprovante" type="file" name="comprovante" accept=".pdf,.png,.jpg,.jpeg"
           <c:if test="${empty solicitacaoEdicao}">required</c:if>>

    <div style="margin-top:1rem;">
      <button type="submit" name="modo" value="rascunho" class="sec">Salvar Rascunho (Status CRIADA)</button>
      <button type="submit" name="modo" value="enviar" class="ok">Salvar e Enviar à Comissão</button>
    </div>
  </form>
</section>
</main>
</body>
</html>
