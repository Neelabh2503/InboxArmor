export async function refreshAuthToken() {
  const refreshToken = localStorage.getItem("refreshToken")

  const response = await fetch(process.env.BACKEND_URI+"/auth/refresh", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ refreshToken }),
  })

  if (!response.ok) {
    throw new Error("Refresh failed")
  }

  const data = await response.json()

  localStorage.setItem("authToken", data.authToken)
  localStorage.setItem("refreshToken", data.refreshToken)

  return data.authToken
}