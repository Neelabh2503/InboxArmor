"use client"

import { useState } from "react"
import { PhoneFrame } from "@/components/phone-frame"
import { BottomNav } from "@/components/bottom-nav"
import { HomeHeader } from "@/components/home/home-header"
import { MessageChart } from "@/components/home/message-chart"
import { CyberTrends } from "@/components/home/cyber-trends"
import { InboxList } from "@/components/inbox/inbox-list"
import { EmailProfile } from "@/components/inbox/email-profile"
import { ProfilePage } from "@/components/screens/profile-screen"
import { SettingsSidebar } from "@/components/settings-sidebar"

type View = "home" | "inbox" | "email-profile" | "profile"

export function AppShell() {
  const [activeTab, setActiveTab] = useState<"home" | "inbox">("home")
  const [currentView, setCurrentView] = useState<View>("home")
  const [currentEmail, setCurrentEmail] = useState("alex.morgan@gmail.com")
  const [settingsOpen, setSettingsOpen] = useState(false)

  function navigateTo(view: View) {
    setCurrentView(view)
    if (view === "home" || view === "inbox") setActiveTab(view)
  }

  function handleTabChange(tab: "home" | "inbox") {
    setActiveTab(tab)
    setCurrentView(tab)
  }

  function handleSettingsNavigate(destination: string) {
    if (destination === "profile") setCurrentView("profile")
    else if (destination === "email-profile") setCurrentView("email-profile")
  }

  function handleSelectEmail(email: string) {
    setCurrentEmail(email)
    setCurrentView("inbox")
    setActiveTab("inbox")
  }

  const showBottomNav = currentView === "home" || currentView === "inbox"

  return (
    <PhoneFrame>
      <div className="relative flex flex-1 flex-col overflow-hidden">
        {/* Settings sidebar overlay */}
        <SettingsSidebar
          isOpen={settingsOpen}
          onClose={() => setSettingsOpen(false)}
          onNavigate={handleSettingsNavigate}
        />

        {/* Screens */}
        <div className="flex flex-1 flex-col overflow-hidden">
          {currentView === "home" && (
            <div className="flex flex-1 flex-col overflow-hidden">
              <HomeHeader
                onOpenProfile={() => navigateTo("profile")}
                onOpenSettings={() => setSettingsOpen(true)}
              />
              <div className="flex-1 overflow-y-auto pb-2 no-scrollbar">
                <MessageChart />
                <CyberTrends />
              </div>
            </div>
          )}

          {currentView === "inbox" && (
            <InboxList
              onOpenProfile={() => navigateTo("email-profile")}
              currentEmail={currentEmail}
            />
          )}

          {currentView === "email-profile" && (
            <EmailProfile
              onBack={() => { setCurrentView("inbox"); setActiveTab("inbox") }}
              currentEmail={currentEmail}
              onSelectEmail={handleSelectEmail}
            />
          )}

          {currentView === "profile" && (
            <ProfilePage
              onBack={() => setCurrentView(activeTab)}
              onNavigate={handleSettingsNavigate}
            />
          )}
        </div>

        {showBottomNav && (
          <BottomNav activeTab={activeTab} onTabChange={handleTabChange} />
        )}
      </div>
    </PhoneFrame>
  )
}
