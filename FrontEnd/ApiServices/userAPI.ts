import { Console } from "console";
import { apiFetch } from "./authAPI";

export async function changePassword(
    oldPassword: string,
    newPassword: string,
    confirmPassword: string
): Promise<any> {
    if (confirmPassword !== newPassword)
        throw Error("New Password and Confirm Password do not match");

    const accessToken = localStorage.getItem("authToken");

    if (!accessToken)
        throw Error("User not authenticated");

    const endPoint =
        process.env.NEXT_PUBLIC_BACKEND_URI + "/users/changePassword";

    const response = await apiFetch(endPoint, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${accessToken}`,
        },
        body: JSON.stringify({
            oldPassword,
            newPassword,
        }),
    });

    if (!response.ok) {
        const err = await response.text();
        throw Error(err || "Failed to change password");
    }

    return await response.json();
}
export async function getClassification(): Promise<any> {
    const CACHE_KEY = "dashboardStats"
    const CACHE_TIME = 5 * 60 * 1000 // 5 minutes

    try {
        const cached = localStorage.getItem(CACHE_KEY)

        if (cached) {
            const parsed = JSON.parse(cached)

            if (Date.now() - parsed.timestamp < CACHE_TIME) {
                return parsed.data
            }
        }

        const accessToken = localStorage.getItem("authToken")

        if (!accessToken) throw new Error("AccessToken Missing")

        const endPoint =
            process.env.NEXT_PUBLIC_BACKEND_URI + "/users/dashBoardStats"

        const response = await apiFetch(endPoint, {
            method: "GET",
            headers: {
                Authorization: `Bearer ${accessToken}`,
            },
        })

        if (!response.ok) 
            throw new Error("Backend Error")

        const data = await response.json()

        localStorage.setItem(
            CACHE_KEY,
            JSON.stringify({
                data,
                timestamp: Date.now(),
            })
        )

        return data
    } catch (err) {
        console.error("Dashboard fetch failed:", err)
        throw err
    }
}



export async function uploadProfilePhoto(file: File): Promise<any> {

  const accessToken = localStorage.getItem("authToken");

  if (!accessToken) throw new Error("User not authenticated");

  const endPoint =
    process.env.NEXT_PUBLIC_BACKEND_URI + "/users/uploadProfilePhoto";

  const formData = new FormData();
  formData.append("file", file);

  const response = await fetch(endPoint, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${accessToken}`,
    },
    body: formData,
  });

  if (!response.ok) {
    throw new Error("Failed to upload profile photo");
  }

  return response.json();
}


export async function getProfilePhoto(): Promise<any> {

  const accessToken = localStorage.getItem("authToken");

  if (!accessToken) throw new Error("User not authenticated");

  const endPoint =
    process.env.NEXT_PUBLIC_BACKEND_URI + "/users/profilePhoto";

  const response = await fetch(endPoint, {
    method: "GET",
    headers: {
      Authorization: `Bearer ${accessToken}`,
    },
  });

  if (!response.ok) {
    throw new Error("Failed to fetch profile photo");
  }

  return response.json();
}