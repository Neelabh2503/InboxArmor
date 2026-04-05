"use client"

import { TrendingUp, AlertTriangle, ExternalLink } from "lucide-react"

interface Trend {
  id: string
  title: string
  summary: string
  severity: "critical" | "warning"
  // date: string
  // source: string
}

const DUMMY_TRENDS: Trend[] = [
  {
    id: "1",
    title: "Surge in AI-Powered Phishing Attacks Targeting Enterprise Email",
    summary:
      "Cybersecurity researchers have identified a 340% increase in AI-generated phishing emails that bypass traditional spam filters. These attacks use large language models to craft highly personalized messages mimicking internal communications, making them nearly indistinguishable from legitimate emails.",
    severity: "critical",
    // date: "Mar 2, 2026",
    // source: "CyberThreat Intelligence",
  },
  {
    id: "2",
    title: "Zero-Day Vulnerability Discovered in Popular Email Encryption Protocol",
    summary:
      "A critical zero-day vulnerability (CVE-2026-1847) has been discovered in the S/MIME encryption standard used by millions of enterprise email clients. The flaw allows attackers to decrypt intercepted emails without requiring the private key. Major email providers are rushing to deploy patches.",
    severity: "warning",
    // date: "Mar 1, 2026",
    // source: "National Vulnerability Database",
  },
]

function SeverityBadge({ severity }: { severity: Trend["severity"] }) {
  if (severity === "critical") {
    return (
      <span className="inline-flex items-center gap-1 rounded-full bg-[#ef4444]/10 px-2.5 py-0.5 text-[10px] font-semibold uppercase tracking-wider text-[#ef4444]">
        <span className="relative flex h-1.5 w-1.5">
          <span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-[#ef4444] opacity-75" />
          <span className="relative inline-flex h-1.5 w-1.5 rounded-full bg-[#ef4444]" />
        </span>
        Critical
      </span>
    )
  }
  return (
    <span className="inline-flex items-center gap-1 rounded-full bg-[#f59e0b]/10 px-2.5 py-0.5 text-[10px] font-semibold uppercase tracking-wider text-[#f59e0b]">
      <span className="h-1.5 w-1.5 rounded-full bg-[#f59e0b]" />
      Warning
    </span>
  )
}

function TrendCard({ trend }: { trend: Trend }) {
  return (
    <article className="rounded-2xl bg-card p-4 shadow-sm ring-1 ring-border transition-all duration-200 active:scale-[0.98]">
      <div className="mb-2.5 flex items-start justify-between gap-3">
        <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#f59e0b]/10">
          {trend.severity === "critical" ? (
            <AlertTriangle className="h-4.5 w-4.5 text-[#ef4444]" strokeWidth={2.2} />
          ) : (
            <TrendingUp className="h-4.5 w-4.5 text-[#f59e0b]" strokeWidth={2.2} />
          )}
        </div>
        <SeverityBadge severity={trend.severity} />
      </div>

      <h3 className="mb-2 font-mono text-sm font-bold leading-snug tracking-tight text-foreground text-balance">
        {trend.title}
      </h3>

      <p className="mb-3 text-xs leading-relaxed text-muted-foreground">
        {trend.summary}
      </p>

      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2 text-[10px] text-muted-foreground">
          {/* <span>{trend.date}</span> */}
          {/* <span className="text-border">|</span> */}
          {/* <span>{trend.source}</span> */}
        </div>
        {/* <button className="flex items-center gap-1 text-[10px] font-semibold text-accent transition-colors hover:text-accent/80">
          Read more
          <ExternalLink className="h-3 w-3" />
        </button> */}
      </div>
    </article>
  )
}

export function CyberTrends() {
  return (
    <div className="mt-5 px-4 pb-4">
      <div className="mb-3 flex items-center justify-between">
        <h2 className="font-mono text-sm font-bold tracking-tight text-foreground">
          Cybersecurity Trends
        </h2>
        {/* <span className="rounded-full bg-accent/10 px-2.5 py-0.5 text-[10px] font-semibold text-accent">
          {DUMMY_TRENDS.length} new
        </span> */}
      </div>
      <div className="flex flex-col gap-3">
        {DUMMY_TRENDS.map((trend) => (
          <TrendCard key={trend.id} trend={trend} />
        ))}
      </div>
    </div>
  )
}