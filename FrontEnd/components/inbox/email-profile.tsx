"use client"

import { Check, Plus, LogOut, Trash2 } from "lucide-react"
import { useRouter } from "next/navigation"
import { ScreenHeader } from "@/components/widgets/screen-header"
import { AvatarCircle } from "@/components/widgets/avatar-circle"
import { connectAccount, getConnectedAccounts, delinkAccount } from "@/ApiServices/emailAPI"
import { useEffect, useState } from "react"

interface EmailProfileProps {
  onBack: () => void
  currentEmail: string
  onSelectEmail: (email: string) => void
}

export function EmailProfile({
  onBack,
  currentEmail,
  onSelectEmail,
}: EmailProfileProps) {

  const router = useRouter()
  const [accounts, setAccounts] = useState<string[]>([])

  /* Load accounts from localStorage on mount */
  useEffect(() => {
    const stored = localStorage.getItem("connectedAccounts")

    if (stored) {
      setAccounts(JSON.parse(stored))
    }
  }, [])

  /* Listen for OAuth popup messages */
  useEffect(() => {
    const handler = async (event: MessageEvent) => {

      if (event.data?.type === "OAUTH_SUCCESS") {
        const data = await getConnectedAccounts()
        setAccounts(data.accounts)
      }

      if (event.data?.type === "OAUTH_FAILED") {
        alert("Failed to connect Gmail")
      }

    }

    window.addEventListener("message", handler)
    return () => window.removeEventListener("message", handler)

  }, [])

  // useEffect(() => {
  //   if (!currentEmail && accounts.length > 0) {
  //     onSelectEmail(accounts[0])
  //   }
  // }, [accounts, currentEmail, onSelectEmail])

  useEffect(() => {
    const storedAccounts = localStorage.getItem("connectedAccounts")
    const storedSelected = localStorage.getItem("currentSelectedAccount")

    if (storedAccounts) {
      const parsed = JSON.parse(storedAccounts)
      setAccounts(parsed)

      if (!currentEmail && storedSelected) {
        onSelectEmail(storedSelected)
      }
    }
  }, [])
  const deleteAccount = async (email: string) => {

    if (email === currentEmail) {
      alert("Cannot delete the active account")
      return
    }

    try {

      await delinkAccount(email)

      const data = await getConnectedAccounts()

      setAccounts(data.accounts)

    } catch (err) {

      console.error(err)
      alert("Failed to remove account")

    }

  }

  return (
    <div className="flex flex-1 flex-col overflow-hidden">

      <ScreenHeader title="Accounts" subtitle="Manage linked emails" onBack={onBack} />

      <div className="flex-1 overflow-y-auto px-5 pb-4 no-scrollbar">

        {/* Active account */}
        <div className="mt-4 mb-2">
          <p className="mb-2 text-[10px] font-semibold uppercase tracking-widest text-muted-foreground">
            Active account
          </p>

          {accounts
            .filter(email => email === currentEmail)
            .map(email => (

              <div
                key={email}
                className="flex items-center gap-3 rounded-2xl bg-accent/10 p-4 ring-1 ring-accent/20"
              >

                <AvatarCircle name={email} size="lg" />

                <div className="min-w-0 flex-1">
                  <p className="text-sm font-bold text-foreground">{email}</p>
                  <p className="truncate text-xs text-muted-foreground">{email}</p>
                </div>

                <div className="flex h-7 w-7 items-center justify-center rounded-full bg-accent">
                  <Check className="h-4 w-4 text-accent-foreground" strokeWidth={2.5} />
                </div>

              </div>

            ))}
        </div>


        {/* Other accounts */}
        <div className="mt-5">

          <p className="mb-2 text-[10px] font-semibold uppercase tracking-widest text-muted-foreground">
            Other accounts
          </p>

          <div className="flex flex-col gap-2">

            {accounts
              .filter(email => email !== currentEmail)
              .map(email => (

                <div
                  key={email}
                  className="flex items-center gap-3 rounded-2xl bg-card p-4 ring-1 ring-border transition-all duration-200 hover:ring-accent/30"
                >

                  <button
                    onClick={() => onSelectEmail(email)}
                    className="flex flex-1 items-center gap-3"
                  >

                    <AvatarCircle name={email} size="md" />

                    <div className="min-w-0 flex-1 text-left">
                      <p className="text-sm font-semibold text-foreground">{email}</p>
                      <p className="truncate text-xs text-muted-foreground">{email}</p>
                    </div>

                  </button>

                  {/* Delete button */}
                  <button title="Button"
                    onClick={() => deleteAccount(email)}
                    className="p-2 rounded-full hover:bg-red-500/10 text-red-500"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>

                </div>

              ))}

          </div>
        </div>


        {/* Add account */}
        <button
          onClick={connectAccount}
          className="mt-4 flex w-full items-center gap-3 rounded-2xl border border-dashed border-border p-4 transition-all hover:border-accent/40 hover:bg-accent/5 active:scale-[0.98]"
        >

          <div className="flex h-11 w-11 items-center justify-center rounded-full bg-secondary">
            <Plus className="h-5 w-5 text-muted-foreground" />
          </div>

          <div className="text-left">
            <p className="text-sm font-semibold text-foreground">Add another account</p>
            <p className="text-xs text-muted-foreground">Link a new email address</p>
          </div>

        </button>
      </div>
    </div>
  )
}