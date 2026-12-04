<%@ include file="cabecalho.jspf" %>
<section>
<h2>Identificação do Discente</h2>
<p>Informe sua matrícula. Caso seja o seu primeiro acesso, informe também seu nome
completo para cadastro automático.</p>
<form method="post" action="${pageContext.request.contextPath}/discente">
<label for="matricula">Matrícula *</label>
<input id="matricula" type="text" name="matricula" maxlength="30" required>
<label for="nome">Nome Completo (obrigatório no primeiro acesso)</label>
<input id="nome" type="text" name="nome" maxlength="160">
<button type="submit">Acessar Painel</button>
</form>
</section>
</main>
</body>
</html>
