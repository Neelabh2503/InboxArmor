"use client"

import { PieChart, Pie, Cell, ResponsiveContainer } from "recharts"
import { Shield } from "lucide-react"
import { useEffect, useState } from "react"
import { SectionHeader } from "@/components/widgets/section-header"
import { getClassification } from "@/ApiServices/userAPI"

interface Range {
  name: string
  value: number
  color: string
}

export function MessageChart() {
  const [rangeData, setRangeData] = useState<Range[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const load = async () => {
      try {
        const data = await getClassification()

        const formatted: Range[] = [
          { name: "Safe", value: data.safe ?? 0, color: "#22c55e" },
          { name: "Low Risk", value: data.lowRisk ?? 0, color: "#3b82f6" },
          { name: "Medium Risk", value: data.mediumRisk ?? 0, color: "#f59e0b" },
          { name: "High Risk", value: data.highRisk ?? 0, color: "#ef4444" },
        ]

        setRangeData(formatted)
      } catch (err) {
        console.error("Chart load failed", err)
      } finally {
        setLoading(false)
      }
    }

    load()
  }, [])

  const TOTAL = rangeData.reduce((sum, d) => sum + d.value, 0)

  if (loading) {
    return (
      <div className="mx-4 mt-4 rounded-2xl bg-card p-5 shadow-sm ring-1 ring-border">
        Loading message analysis...
      </div>
    )
  }

  return (
    <div className="mx-4 mt-4 rounded-2xl bg-card p-5 shadow-sm ring-1 ring-border">
      <SectionHeader
        icon={Shield}
        iconBg="bg-accent/10"
        title="Message Analysis"
        subtitle={`${TOTAL} messages scanned`}
        className="mb-4"
      />

      <div className="flex items-center gap-4">

        {/* Chart */}
        <div className="relative h-[140px] w-[140px] shrink-0">
          <ResponsiveContainer width="100%" height="100%">
            <PieChart>
              <Pie
                data={rangeData}
                cx="50%"
                cy="50%"
                innerRadius={42}
                outerRadius={64}
                paddingAngle={3}
                dataKey="value"
              >
                {rangeData.map((entry, index) => (
                  <Cell key={index} fill={entry.color} />
                ))}
              </Pie>
            </PieChart>
          </ResponsiveContainer>

          <div className="absolute inset-0 flex flex-col items-center justify-center">
            <span className="font-mono text-2xl font-bold text-foreground">
              {TOTAL}
            </span>
            <span className="text-[10px] text-muted-foreground">Total</span>
          </div>
        </div>

        {/* Legend */}
        <div className="flex flex-1 flex-col gap-2.5">
          {rangeData.map((range) => (
            <div key={range.name} className="flex items-center gap-2.5">
              <div
                className="h-3 w-3 shrink-0 rounded-full"
                style={{ backgroundColor: range.color }}
              />
              <div className="flex flex-1 items-center justify-between">
                <span className="text-xs text-muted-foreground">
                  {range.name}
                </span>
                <span className="font-mono text-xs font-semibold text-foreground">
                  {range.value}
                </span>
              </div>
            </div>
          ))}
        </div>

      </div>
    </div>
  )
}