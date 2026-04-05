"use client"

import { cn } from "@/lib/utils"
import type { LucideIcon } from "lucide-react"

interface SectionHeaderProps {
  icon?: LucideIcon
  iconColor?: string
  iconBg?: string
  title: string
  subtitle?: string
  trailing?: React.ReactNode
  className?: string
}

export function SectionHeader({
  icon: Icon,
  iconColor,
  iconBg = "bg-accent/10",
  title,
  subtitle,
  trailing,
  className,
}: SectionHeaderProps) {
  return (
    <div className={cn("flex items-center justify-between", className)}>
      <div className="flex items-center gap-2.5">
        {Icon && (
          <div
            className={cn(
              "flex h-9 w-9 items-center justify-center rounded-xl",
              iconBg
            )}
          >
            <Icon
              className="h-4.5 w-4.5"
              style={iconColor ? { color: iconColor } : undefined}
              strokeWidth={2.2}
            />
          </div>
        )}
        <div>
          <h2 className="font-mono text-sm font-bold tracking-tight text-foreground">
            {title}
          </h2>
          {subtitle && (
            <p className="text-[11px] text-muted-foreground">{subtitle}</p>
          )}
        </div>
      </div>
      {trailing}
    </div>
  )
}
