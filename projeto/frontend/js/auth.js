async function loginCliente(event) {
  if (event) event.preventDefault();

  try {
    setMessage("A validar login do cliente...");
    const authData = await apiRequest("/api/auth/login-cliente", {
      method: "POST",
      body: JSON.stringify({
        email: getValue("clienteLoginEmail"),
        password: getValue("clienteLoginPassword")
      })
    });

    saveSession(authData);
    window.location.href = getHomePage();
  } catch (error) {
    setMessage(error.message || "Login invalido.", "error");
  }
}

async function loginFuncionario(event) {
  if (event) event.preventDefault();

  try {
    setMessage("A validar login do funcionario...");
    const authData = await apiRequest("/api/auth/login-funcionario", {
      method: "POST",
      body: JSON.stringify({
        email: getValue("funcionarioLoginEmail"),
        password: getValue("funcionarioLoginPassword")
      })
    });

    saveSession(authData);
    window.location.href = getHomePage();
  } catch (error) {
    setMessage(error.message || "Login invalido.", "error");
  }
}
