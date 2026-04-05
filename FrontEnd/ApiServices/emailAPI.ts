import { apiFetch } from "./authAPI"


export async function getEmailMetaData(
  pgno: number,
  size: number,
  email: string
): Promise<any> {

  const accessToken = localStorage.getItem("authToken");
  if (!accessToken) throw new Error("AccessToken Missing");

  const endPoint =
    process.env.NEXT_PUBLIC_BACKEND_URI +
    `/emails/getEmails?PageNo=${pgno}&size=${size}&targetEmail=${email}`;

  const response = await apiFetch(endPoint, {
    method: "GET",
    headers: {
      Authorization: "Bearer " + accessToken,
    },
  });

  if (!response.ok)
    throw new Error("Unable to fetch Email Metadata");

  const data = await response.json();

  return data;
}


export async function getConnectedAccounts(): Promise<any> {
    let accessToken = localStorage.getItem("authToken");
    if (accessToken == null)
        throw new Error("AccessToken Missing");

    const endPoint = process.env.NEXT_PUBLIC_BACKEND_URI + "/emails/getConnectedAccounts";

    const response = await apiFetch(endPoint, {
        method: "GET",
        headers: {
            Authorization: accessToken,
        }
    });

    if (!response.ok)
        throw new Error("Invalid Tokens or Email not Registered");

    const data = await response.json();
    console.log(data);

    localStorage.setItem("connectedAccounts", JSON.stringify(data.accounts));

    let currentSelectedAccount = localStorage.getItem("currentSelectedAccount");

    if (currentSelectedAccount === null) {
        if (data.accounts.length > 0) {
            localStorage.setItem("currentSelectedAccount", data.accounts[0]);
        }

        return data;
    }

    let isPres = false;

    for (const acc of data.accounts) {
        if (acc === currentSelectedAccount) {
            isPres = true;
            break;
        }
    }

    if (!isPres && data.accounts.length > 0) {
        localStorage.setItem("currentSelectedAccount", data.accounts[0]);
    }
    return data;
}



export async function connectAccount(): Promise<any> {

    const endPoint = process.env.NEXT_PUBLIC_BACKEND_URI + "/oauth/google";
    let accessToken = localStorage.getItem("authToken");
    if (accessToken == null)
        throw new Error("AccessToken Missing");

    const response = await apiFetch(endPoint,
        {
            method: "GET",
            headers:
            {
                Authorization:"Bearer "+accessToken,
            },
        }
    )

    if (!response.ok)
        throw new Error("Failed to Initialize the Process!")

    const redirectUrl = await response.text();
    // window.location.href = redirectUrl;


    const width = 500
    const height = 600

    const left = window.screenX + (window.innerWidth - width) / 2
    const top = window.screenY + (window.innerHeight - height) / 2

    window.open(redirectUrl,
        "google-oauth",
        `width=${width},height=${height},left=${left},top=${top}`
    )
}



export async function delinkAccount(email:string):Promise<any>
{
    const endPoint = process.env.NEXT_PUBLIC_BACKEND_URI + "/emails/deleteAccount?email="+email;
    let accessToken = localStorage.getItem("authToken");

    // console.log(endPoint)
    if (accessToken == null)
        throw new Error("AccessToken Missing");

    const response = await apiFetch(endPoint,
        {
            method: "GET",
            headers:
            {
                Authorization:"Bearer "+accessToken,
                
            },
        }
    )

    if (!response.ok)
        throw new Error("Failed to Delink the Account.")
}


export async function fetchFullEmail(gmailId:string):Promise<any>
{
    const accessToken = localStorage.getItem("authToken");
  if (!accessToken) throw new Error("AccessToken Missing");

  const endPoint =
    process.env.NEXT_PUBLIC_BACKEND_URI +
    `/emails/getFullEmail?gmailId=${gmailId}`;

  const response = await apiFetch(endPoint, {
    method: "GET",
    headers: {
      Authorization: "Bearer " + accessToken,
    },
  });

  if (!response.ok)
    throw new Error("Unable to fetch Email Metadata");

  return await response.json();
}