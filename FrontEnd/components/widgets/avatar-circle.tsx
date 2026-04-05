"use client"

import { cn } from "@/lib/utils"

interface AvatarCircleProps {
  name: string
  color?: string
  size?: "sm" | "md" | "lg" | "xl"
  ring?: boolean
  className?: string
}

const SIZE_MAP = {
  sm: "h-9 w-9 text-xs",
  md: "h-11 w-11 text-sm",
  lg: "h-14 w-14 text-base",
  xl: "h-24 w-24 text-3xl",
}

export function AvatarCircle({
  name,
  color = "#3b82f6",
  size = "md",
  ring = false,
  className,
}: AvatarCircleProps) {
  return (
    <div
      className={cn(
        "flex shrink-0 items-center justify-center rounded-full font-bold text-card",
        SIZE_MAP[size],
        ring && "ring-2 ring-accent/30",
        className
      )}
      style={{ backgroundColor: color }}
    >
      {name.charAt(0).toUpperCase()}
    </div>
  )
}
