"use client"

import { Home, Mail } from "lucide-react"
import { cn } from "@/lib/utils"

interface BottomNavProps {
  activeTab: "home" | "inbox"
  onTabChange: (tab: "home" | "inbox") => void
  inboxBadge?: number
}

const TABS = [
  { key: "home" as const, label: "Home", icon: Home },
  { key: "inbox" as const, label: "Inbox", icon: Mail },
]

export function BottomNav({ activeTab, onTabChange, inboxBadge }: BottomNavProps) {
  return (
    <nav className="relative flex items-center justify-around border-t border-border bg-card/95 px-2 pb-5 pt-2 backdrop-blur-md shadow-[0_-1px_3px_rgba(0,0,0,0.1)]">
      {TABS.map((tab) => {
        const isActive = activeTab === tab.key
        const badge = tab.key === "inbox" ? inboxBadge : undefined
        return (
          <button
            key={tab.key}
            onClick={() => onTabChange(tab.key)}
            className={cn(
              "relative flex flex-col items-center gap-0.5 px-6 py-1.5 transition-all duration-200",
              isActive && "scale-105"
            )}
            aria-label={tab.label}
            aria-current={isActive ? "page" : undefined}
          >
            {isActive && (
              <span className="absolute -top-2 h-1 w-8 rounded-full bg-accent" />
            )}
            <span className="relative">
              <tab.icon
                className={cn(
                  "h-5.5 w-5.5 transition-colors duration-200",
                  isActive ? "text-accent" : "text-muted-foreground"
                )}
                strokeWidth={isActive ? 2.4 : 1.8}
              />
              {badge && badge > 0 && (
                <span className="absolute -right-2.5 -top-1.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-[#ef4444] px-1 text-[9px] font-bold text-card">
                  {badge}
                </span>
              )}
            </span>
            <span
              className={cn(
                "text-[10px] font-semibold transition-colors duration-200",
                isActive ? "text-accent" : "text-muted-foreground"
              )}
            >
              {tab.label}
            </span>
          </button>
        )
      })}
    </nav>
  )
}
