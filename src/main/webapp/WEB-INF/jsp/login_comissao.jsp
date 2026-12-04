<%@ include file="cabecalho.jspf" %>
<section>
<h2>Acesso Restrito — Comissões, Coordenação e Secretaria</h2>
<p class="muted">Apenas servidores com mandato ativo e vigente na data atual podem
autenticar-se.</p>
<form method="post" action="${pageContext.request.contextPath}/comissao/login">
<label for="login">Login *</label>
<input id="login" type="text" name="login" autocomplete="username" required>
<label for="senha">Senha *</label>
<input id="senha" type="password" name="senha" autocomplete="current-password"
required>
<button type="submit">Entrar</button>
</form>
</section>
</main>
</body>
</html>
