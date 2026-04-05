"use client"

import { Signal, Wifi, BatteryFull } from "lucide-react"

export function StatusBar() {
  const now = new Date()
  const time = now.toLocaleTimeString("en-US", {
    hour: "numeric",
    minute: "2-digit",
    hour12: true,
  })

  return (
    <div className="flex items-center justify-between bg-card/80 px-5 pb-1 pt-2 backdrop-blur-md">
      <span className="font-mono text-[11px] font-semibold text-foreground">
        {time}
      </span>
      <div className="flex items-center gap-1.5">
        <Signal className="h-3.5 w-3.5 text-foreground" strokeWidth={2.5} />
        <Wifi className="h-3.5 w-3.5 text-foreground" strokeWidth={2.5} />
        <BatteryFull className="h-3.5 w-3.5 text-foreground" strokeWidth={2.5} />
      </div>
    </div>
  )
}
