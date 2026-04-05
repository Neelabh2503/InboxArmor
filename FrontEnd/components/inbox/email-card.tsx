"use client"

import { useState, useEffect } from "react"
// import { Star} from "lucide-react"
import { cn } from "@/lib/utils"
import { AvatarCircle } from "@/components/widgets/avatar-circle"
import { ConfidenceBar } from "@/components/widgets/confidence-indicator"
import type { EmailMeta } from "@/lib/constants"
import { CATEGORY_CONFIG } from "@/lib/constants"

interface EmailCardProps {
  email: EmailMeta
  onToggleStar: (id: string) => void
  onSelect: (email: EmailMeta) => void
  animationDelay: number
}

export function EmailCard({
  email,
  onToggleStar,
  onSelect,
  animationDelay,
}: EmailCardProps) {
  const config = CATEGORY_CONFIG[email.category]
  const [isVisible, setIsVisible] = useState(false)

  useEffect(() => {
    const timer = setTimeout(() => setIsVisible(true), animationDelay)
    return () => clearTimeout(timer)
  }, [animationDelay])

  
  return (
    <article
      onClick={() => onSelect(email)}
      className={cn(
        "flex cursor-pointer gap-3 rounded-2xl p-3.5 transition-all duration-300",
        "ring-1 ring-border shadow-sm",
        !email.isRead && "bg-accent/5 ring-accent/20",
        email.isRead && "bg-card",
        "active:scale-[0.98] hover:ring-accent/40",
        isVisible ? "translate-y-0 opacity-100" : "translate-y-3 opacity-0"
      )}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === "Enter") onSelect(email)
      }}
    >
      {/* Avatar */}
      <div className="relative shrink-0">
        <AvatarCircle name={email.senderName} color={email.avatarColor} size="md" />
        {!email.isRead && (
          <span className="absolute -right-0.5 -top-0.5 h-3 w-3 rounded-full border-2 border-card bg-[#3b82f6]" />
        )}
      </div>

      {/* Content */}
      <div className="min-w-0 flex-1">
        <div className="mb-0.5 flex items-center justify-between gap-2">
          <span
            className={cn(
              "truncate text-sm",
              !email.isRead ? "font-bold text-foreground" : "font-medium text-foreground"
            )}
          >
            {email.senderName}
          </span>
          <span className="shrink-0 text-[10px] text-muted-foreground">
            {email.timestamp}
          </span>
        </div>

        <p
          className={cn(
            "mb-0.5 truncate text-xs",
            !email.isRead ? "font-semibold text-foreground" : "text-muted-foreground"
          )}
        >
          {email.subject}
        </p>

        <p className="mb-2 line-clamp-1 text-[11px] leading-relaxed text-muted-foreground">
          {email.preview}
        </p>

        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <span
              className={cn(
                "inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-[9px] font-semibold uppercase tracking-wider",
                config.bg
              )}
              style={{ color: config.color }}
            >
              <span className="h-1 w-1 rounded-full" style={{ backgroundColor: config.color }} />
              {config.label}
            </span>


            <ConfidenceBar score={email.confidenceScore} />
          </div>

          <button
            onClick={(e) => {
              e.stopPropagation()
              onToggleStar(email.id)
            }}
            className="group/star -m-1 p-1"
            aria-label={email.isStarred ? "Unstar message" : "Star message"}
          >
          </button>
        </div>
      </div>
    </article>
  )
}
