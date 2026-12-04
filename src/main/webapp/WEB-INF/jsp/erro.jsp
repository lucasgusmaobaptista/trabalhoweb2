<%@ include file="cabecalho.jspf" %>
<section>
  <h2 style="color:#b91c1c;">Não foi possível concluir a operação</h2>
  <p role="alert"><c:out value="${erroMensagem}"/></p>
  <p><a href="javascript:history.back()">Voltar para a página anterior</a></p>
</section>
</main>
</body>
</html>
