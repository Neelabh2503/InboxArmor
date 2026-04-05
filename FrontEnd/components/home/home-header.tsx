"use client"

import { Menu } from "lucide-react"
import {useState,useEffect} from "react"

interface HomeHeaderProps {
  onOpenProfile: () => void
  onOpenSettings: () => void
  userName?: string
}

export function HomeHeader({
  onOpenProfile,
  onOpenSettings,
}: HomeHeaderProps) 
{
  const [userName, setUserName] = useState("U")
  useEffect(() => {
    const email = localStorage.getItem("email")
    if (email) {
      setUserName(email)
    }
  }, [])

  return (
    <header className="flex items-center justify-between bg-card/95 px-5 pb-2 pt-3 backdrop-blur-md border-b border-border shadow-[0_1px_3px_rgba(0,0,0,0.15)]">
      <div className="flex items-center gap-2.5">
        <button
          onClick={onOpenSettings}
          className="flex h-10 w-10 items-center justify-center rounded-xl bg-secondary transition-colors hover:bg-secondary/80"
          aria-label="Open settings"
        >
          <Menu className="h-5 w-5 text-foreground" strokeWidth={2} />
        </button>
        <div>
          <div className="flex items-center gap-1.5">
            {/* <Shield className="h-4 w-4 text-accent" strokeWidth={2.5} /> */}
            <h1 className="font-mono text-base font-bold tracking-tight text-foreground">
              Inbox Armor
            </h1>
          </div>
          <p className="text-[11px] text-muted-foreground">Dashboard</p>
        </div>
      </div>
      <button
        onClick={onOpenProfile}
        className="relative flex h-10 w-10 items-center justify-center overflow-hidden rounded-full bg-accent text-sm font-bold text-accent-foreground ring-2 ring-accent/30 transition-all hover:ring-accent/60"
        aria-label="Open profile"
      >
        {userName?.charAt(0)?.toUpperCase()}
      </button>
    </header>
  )
}