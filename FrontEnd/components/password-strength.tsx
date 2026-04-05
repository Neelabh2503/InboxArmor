"use client"

import { cn } from "@/lib/utils"
import type { PasswordStrength } from "@/lib/validation"

interface PasswordStrengthBarProps {
  strength: PasswordStrength
  visible: boolean
}

export function PasswordStrengthBar({ strength, visible }: PasswordStrengthBarProps) {
  if (!visible) return null

  return (
    <div className="flex items-center gap-3">
      <div className="flex flex-1 gap-1">
        {Array.from({ length: 5 }).map((_, i) => (
          <div
            key={i}
            className={cn(
              "h-1.5 flex-1 rounded-full transition-all duration-300",
              i < strength.score ? strength.color : "bg-border"
            )}
          />
        ))}
      </div>
      <span className="text-xs font-medium text-muted-foreground">
        {strength.label}
      </span>
    </div>
  )
}
