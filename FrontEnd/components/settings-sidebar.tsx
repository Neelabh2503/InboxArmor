"use client"

import { useTheme } from "next-themes"
import { useRouter } from "next/navigation"
import {
  X,
  Shield,
  Bell,
  Lock,
  Globe,
  HelpCircle,
  Info,
  FileText,
  ChevronRight,
  Moon,
  Sun,
  User,
  Mail,
  Database,
  Zap,
  LogOut,
} from "lucide-react"
import { cn } from "@/lib/utils"
import { Switch } from "@/components/ui/switch"
import { logOut } from "@/ApiServices/authAPI"
interface SettingsItem {
  icon: React.ElementType
  label: string
  description?: string
  iconColor: string
  iconBg: string
  href?: string
}

const SETTINGS_SECTIONS: { title: string; items: SettingsItem[] }[] = [
  {
    title: "Account",
    items: [
      { icon: User, label: "Profile", description: "Photo, name, details", iconColor: "#3b82f6", iconBg: "bg-[#3b82f6]/10", href: "profile" },
      { icon: Mail, label: "Linked Emails", description: "Manage connected accounts", iconColor: "#06b6d4", iconBg: "bg-[#06b6d4]/10", href: "email-profile" },
      // { icon: Lock, label: "Security", description: "Password, 2FA, sessions", iconColor: "#22c55e", iconBg: "bg-[#22c55e]/10", href: "profile" },
    ],
  },
  {
    title: "Preferences",
    items: [
      { icon: Bell, label: "Notifications", description: "Alerts and push settings", iconColor: "#f59e0b", iconBg: "bg-[#f59e0b]/10" },
      { icon: Shield, label: "Scan Settings", description: "Sensitivity, auto-scan", iconColor: "#8b5cf6", iconBg: "bg-[#8b5cf6]/10" },
      // { icon: Database, label: "Data & Storage", description: "Cache, sync frequency", iconColor: "#ec4899", iconBg: "bg-[#ec4899]/10" },
      // { icon: Globe, label: "Language", description: "English (US)", iconColor: "#06b6d4", iconBg: "bg-[#06b6d4]/10" },
    ],
  },
  {
    title: "Support",
    items: [
      { icon: HelpCircle, label: "Help Center", description: "FAQs, guides", iconColor: "#3b82f6", iconBg: "bg-[#3b82f6]/10" },
      { icon: FileText, label: "Privacy Policy", iconColor: "#6b7280", iconBg: "bg-[#6b7280]/10" },
      { icon: Info, label: "About", description: "Version 2.1.0", iconColor: "#6b7280", iconBg: "bg-[#6b7280]/10" },
    ],
  },
]

interface SettingsSidebarProps {
  isOpen: boolean
  onClose: () => void
  onNavigate: (destination: string) => void
}

export function SettingsSidebar({ isOpen, onClose, onNavigate }: SettingsSidebarProps) {
  const { theme, setTheme } = useTheme()
  const router = useRouter()
  const isDark = theme === "dark"

  return (
    <>
      {/* Backdrop */}
      <div
        className={cn(
          "absolute inset-0 z-40 bg-background/60 backdrop-blur-sm transition-opacity duration-300",
          isOpen ? "opacity-100" : "pointer-events-none opacity-0"
        )}
        onClick={onClose}
        aria-hidden
      />

      {/* Sidebar panel */}
      <div
        className={cn(
          "absolute inset-y-0 left-0 z-50 flex w-[85%] max-w-[320px] flex-col bg-card shadow-2xl transition-transform duration-300 ease-out",
          "rounded-r-3xl border-r border-border",
          isOpen ? "translate-x-0" : "-translate-x-full"
        )}
        role="dialog"
        aria-label="Settings"
      >
        {/* Header */}
        <div className="flex items-center justify-between border-b border-border px-5 pb-3 pt-5">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-accent/10">
              <Zap className="h-4.5 w-4.5 text-accent" strokeWidth={2.2} />
            </div>
            <h2 className="font-mono text-base font-bold tracking-tight text-foreground">
              Settings
            </h2>
          </div>
          <button
            onClick={onClose}
            className="flex h-9 w-9 items-center justify-center rounded-xl transition-colors hover:bg-secondary"
            aria-label="Close settings"
          >
            <X className="h-5 w-5 text-muted-foreground" />
          </button>
        </div>

        {/* Content */}
        <div className="flex-1 overflow-y-auto px-4 pb-6 pt-3 no-scrollbar">
          {/* Dark mode toggle */}
          <div className="mb-4 flex items-center justify-between rounded-2xl bg-secondary/50 p-4 ring-1 ring-border">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#f59e0b]/10">
                {isDark ? (
                  <Moon className="h-5 w-5 text-[#f59e0b]" strokeWidth={2.2} />
                ) : (
                  <Sun className="h-5 w-5 text-[#f59e0b]" strokeWidth={2.2} />
                )}
              </div>
              <div>
                <p className="text-sm font-semibold text-foreground">Dark Mode</p>
                <p className="text-[11px] text-muted-foreground">{isDark ? "Currently on" : "Currently off"}</p>
              </div>
            </div>
            <Switch checked={isDark} onCheckedChange={(checked) => setTheme(checked ? "dark" : "light")} />
          </div>

          {/* Sections */}
          {SETTINGS_SECTIONS.map((section) => (
            <div key={section.title} className="mb-4">
              <p className="mb-2 px-1 text-[10px] font-semibold uppercase tracking-widest text-muted-foreground">
                {section.title}
              </p>
              <div className="flex flex-col gap-1">
                {section.items.map((item) => (
                  <button
                    key={item.label}
                    onClick={() => {
                      if (item.href) { onNavigate(item.href); onClose() }
                    }}
                    className="flex items-center gap-3 rounded-xl px-3 py-3 transition-all hover:bg-secondary/60 active:scale-[0.98]"
                  >
                    <div className={cn("flex h-9 w-9 shrink-0 items-center justify-center rounded-xl", item.iconBg)}>
                      <item.icon className="h-4.5 w-4.5" style={{ color: item.iconColor }} strokeWidth={2.2} />
                    </div>
                    <div className="min-w-0 flex-1 text-left">
                      <p className="text-sm font-semibold text-foreground">{item.label}</p>
                      {item.description && (
                        <p className="text-[11px] text-muted-foreground">{item.description}</p>
                      )}
                    </div>
                    <ChevronRight className="h-4 w-4 shrink-0 text-muted-foreground/40" />
                  </button>
                ))}
              </div>
            </div>
          ))}

          {/* Logout */}
          <div className="mt-2 border-t border-border pt-4">
            <button
              onClick={() => {
                onClose();
                logOut();
                router.push("/signin")
              }}
              className="flex w-full items-center gap-3 rounded-xl px-3 py-3 text-[#ef4444] transition-all hover:bg-[#ef4444]/5 active:scale-[0.98]"
            >
              <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#ef4444]/10">
                <LogOut className="h-4.5 w-4.5" strokeWidth={2.2} />
              </div>
              <div className="min-w-0 flex-1 text-left">
                <p className="text-sm font-semibold">Log Out</p>
                <p className="text-[11px] opacity-70">Sign out of your account</p>
              </div>
            </button>
          </div>
        </div>
      </div>
    </>
  )
}
