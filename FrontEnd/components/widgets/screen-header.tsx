"use client"

import { ArrowLeft } from "lucide-react"
import { cn } from "@/lib/utils"

interface ScreenHeaderProps {
  title: string
  subtitle?: string
  onBack?: () => void
  leading?: React.ReactNode
  trailing?: React.ReactNode
  elevated?: boolean
  className?: string
}

export function ScreenHeader({
  title,
  subtitle,
  onBack,
  leading,
  trailing,
  elevated = true,
  className,
}: ScreenHeaderProps) {
  return (
    <header
      className={cn(
        "flex items-center gap-3 bg-card/95 px-5 pb-3 pt-3 backdrop-blur-md",
        elevated && "border-b border-border shadow-[0_1px_3px_rgba(0,0,0,0.15)]",
        className
      )}
    >
      {onBack && (
        <button
          onClick={onBack}
          className="flex h-9 w-9 items-center justify-center rounded-xl transition-colors hover:bg-secondary"
          aria-label="Go back"
        >
          <ArrowLeft className="h-5 w-5 text-foreground" />
        </button>
      )}
      {leading}
      <div className="min-w-0 flex-1">
        <h1 className="truncate font-mono text-base font-bold tracking-tight text-foreground">
          {title}
        </h1>
        {subtitle && (
          <p className="text-[11px] text-muted-foreground">{subtitle}</p>
        )}
      </div>
      {trailing}
    </header>
  )
}
