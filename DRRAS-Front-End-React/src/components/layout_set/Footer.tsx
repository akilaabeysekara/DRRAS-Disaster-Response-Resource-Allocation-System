import { Link } from "react-router-dom";

import {
  AlertTriangle,
  HandHelping,
  House,
  HandCoins,
  BookOpen,
  type LucideIcon,
} from "lucide-react";

// Footer action type
type FooterAction = {
  label: string;
  icon: LucideIcon;
  path: string;
};

const Footer = () => {
  const footerActions: FooterAction[] = [
    {
      label: "Report Disaster",
      icon: AlertTriangle,
      path: "/operations",
    },
    {
      label: "Request Help",
      icon: HandHelping,
      path: "/victim-requests",
    },
    {
      label: "Find Shelter",
      icon: House,
      path: "/operations?tab=shelters",
    },
    {
      label: "Donate",
      icon: HandCoins,
      path: "/donations",
    },
    {
      label: "Emergency Guide",
      icon: BookOpen,
      path: "/decision-support",
    },
  ];

  return (
    <footer
      className="
        fixed
        bottom-0
        left-0
        right-0
        z-50

        flex
        h-16
        items-center
        justify-center

        border-t
        border-slate-700/70

        bg-[#0f172a]

        px-4
      "
    >
      <div
        className="
          flex
          w-full
          items-center
          justify-center
          gap-4

          max-lg:gap-2

          max-md:justify-between
        "
      >
        {footerActions.map((action) => {
          const Icon = action.icon;

          return (
            <Link
              key={action.label}
              to={action.path}
              className="
                flex
                h-9
                items-center
                justify-center
                gap-2

                rounded-full

                bg-[#1e2a40]

                px-5

                text-sm
                font-medium
                text-slate-200

                whitespace-nowrap

                transition-all
                duration-200

                hover:bg-[#2b3b55]
                hover:text-white

                active:scale-95

                max-lg:px-3
                max-lg:text-xs

                max-md:flex-1
                max-md:flex-col
                max-md:gap-1
                max-md:h-12
                max-md:rounded-xl
                max-md:px-1
                max-md:text-[9px]
              "
            >
              <Icon
                size={16}
                strokeWidth={2.2}
                className="
                  shrink-0
                  text-blue-400

                  max-md:h-[17px]
                  max-md:w-[17px]
                "
              />

              <span>{action.label}</span>
            </Link>
          );
        })}
      </div>
    </footer>
  );
};

export default Footer;