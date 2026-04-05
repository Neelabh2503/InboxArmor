import { getConnectedAccounts } from "./emailAPI"

export async function apiFetch(url: string, options: RequestInit): Promise<Response> {

  let accessToken = localStorage.getItem("authToken")

  let response = await fetch(url, {
    ...options,
    headers: {
      ...(options.headers || {}),
      Authorization: `Bearer ${accessToken}`,
      "ngrok-skip-browser-warning": "true"
    },
  })

  if (response.status === 401 || response.status === 403 ) {

    console.log("Access token expired. Refreshing...")

    await refreshTokens()

    accessToken = localStorage.getItem("authToken")

    response = await fetch(url, {
      ...options,
      headers: {
        ...(options.headers || {}),
        Authorization: `Bearer ${accessToken}`,
        "ngrok-skip-browser-warning": "true"
      },
    })
  }

  return response
}

export async function refreshTokens()
{
    let refreshToken=localStorage.getItem("refreshToken")
    if(refreshToken===null || refreshToken===undefined)
        return

    const endPoint=process.env.NEXT_PUBLIC_BACKEND_URI+"/auth/refresh";
    const response=await fetch(endPoint,
        {
            method:"POST",
            headers:{
                "Content-Type":"application/json",
            },
            body:
            JSON.stringify(
                {
                    oldRefreshToken: refreshToken,
                }
            )
        }
    )

    if(!response.ok)
        throw new Error("Failed TO Refresh Tokens. Maybe Problem with RefreshToken Also")


    console.log("FETCHED NEW TOKENS!!")
    const {AccessToken,rerefreshToken}=await response.json();
    localStorage.setItem("authToken",AccessToken)
    localStorage.setItem("refreshToken",rerefreshToken)
}




export async function registerUser(name:String,email: String,password: String): Promise<any>
{
    const endPoint=process.env.NEXT_PUBLIC_BACKEND_URI+"/auth/registerUser";
    console.log("INSIDE REGISTER FUNCTION: ")
    console.log(endPoint)
    const response= await fetch(endPoint,
        {
            method:"POST",
            headers:{
                "Content-Type":"application/json",
            },
            body:
            JSON.stringify({
                name,
                email,
                password,
            })
        }
    )
    if(!response.ok)
        throw new Error("Registeration Failed!");

}



export async function sendVerificationLink(email: string): Promise<any>
{
    const endPoint=process.env.NEXT_PUBLIC_BACKEND_URI+"/auth/verifyEmail";
    const response=await fetch(
        endPoint,
        {
            method:"POST",
            headers:{
                "Content-Type":"application/json",
            },
            body:
            JSON.stringify(
                {
                    email,
                }
            )
        }
    )


    if(!response.ok)
        throw new Error("Failed To send Verification Link!");
}


export async function logOut():Promise<any>
{
    let RefreshToken=localStorage.getItem("refreshToken");
    const endPoint=process.env.NEXT_PUBLIC_BACKEND_URI+"/auth/logout";   
    const response=fetch(endPoint,
        {
            method:"POST",
            headers:{
                "Content-Type":"application/json",
            },
            body:
            JSON.stringify(
                {
                    refreshTokens,
                }
            )
        }
    )
    localStorage.clear();
}


export async function fetchLoggedInuserInfo(): Promise<any> {

//   console.log("finding userInfo")

  const endPoint = process.env.NEXT_PUBLIC_BACKEND_URI + "/users/userInfo"

  const response = await apiFetch(endPoint, {
    method: "GET",
  })

  if (!response.ok) {
    const text = await response.text()
    console.error(text)
    throw new Error("Failed to fetch user info")
  }

//   console.log(response)
//   const text = await response.text()
// console.log("BODY:", text)
  const data = await response.json()
  localStorage.setItem("email", data.email)
  localStorage.setItem("username", data.username)
}

export async function logIn(email:string,password:string):Promise<any>
{
    const loginResponse = await fetch(process.env.NEXT_PUBLIC_BACKEND_URI + "/auth/login", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body:
          JSON.stringify(
            {
              email: email,
              password: password,
            }
          )
      })


      if (!loginResponse.ok)
        throw new Error("Invalivd Credentials")

      // console.log("Response from login: ")
      // console.log(loginResponse)

      const tokenData = await loginResponse.json()

      const { AccessToken, rerefreshToken } = tokenData

      localStorage.setItem("authToken", AccessToken)
      localStorage.setItem("refreshToken", rerefreshToken)
      
      await fetchLoggedInuserInfo()
      getConnectedAccounts()
}

export async function forgotPassword(email:string):Promise<any>
{
    const endPoint = process.env.NEXT_PUBLIC_BACKEND_URI + "/auth/forgotPassword?email="+email;
    const response = await fetch(endPoint, {
    method: "POST",
    headers:{
        "ngrok-skip-browser-warning": "true",
    }
    })
    console.log("heree")
    const data = await response.json()
    console.log(data)
    if(!response.ok)
        throw new Error("Email not Registered")
}