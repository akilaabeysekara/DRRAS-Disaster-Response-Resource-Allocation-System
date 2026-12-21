import { useEffect, type ReactNode } from "react";
import { Link, useLocation } from "react-router-dom";
import { dmcLines, emergencyContacts, fireContact } from "../../lib/emergencyContacts";

function Page({ title, lede, children }: { title: string; lede: string; children: ReactNode }) {
  return (
    <article className="mx-auto w-full max-w-3xl">
      <header>
        <p className="text-xs font-semibold uppercase tracking-wide text-sky-700 dark:text-sky-300">DRRAS</p>
        <h1 className="mt-1 text-3xl font-semibold tracking-tight text-slate-900 dark:text-white">{title}</h1>
        <p className="mt-3 text-base leading-7 text-slate-600 dark:text-slate-300">{lede}</p>
      </header>
      <div className="mt-6 space-y-8 rounded-2xl border border-slate-200 bg-white p-5 text-sm leading-6 text-slate-700 shadow-sm dark:border-slate-800 dark:bg-slate-900 dark:text-slate-200 sm:p-8">{children}</div>
    </article>
  );
}

function Section({ title, children, id }: { title: string; children: ReactNode; id?: string }) {
  return (
    <section id={id} className="scroll-mt-36">
      <h2 className="text-lg font-semibold text-slate-900 dark:text-white">{title}</h2>
      <div className="mt-2 space-y-3">{children}</div>
    </section>
  );
}

function PhoneList() {
  return (
    <ul className="space-y-2">
      {emergencyContacts.map((contact) => (
        <li key={contact.number}>
          <a className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" href={contact.tel}>
            {contact.number}
          </a>{" "}
          - {contact.service}
        </li>
      ))}
      <li>
        <a className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" href={fireContact.tel}>
          {fireContact.number}
        </a>{" "}
        - {fireContact.service}
      </li>
      {dmcLines.map((line) => (
        <li key={line.tel + line.display}>
          <a className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" href={line.tel}>
            {line.display}
          </a>{" "}
          - {line.label}
        </li>
      ))}
    </ul>
  );
}

export function AboutPage() {
  return (
    <Page
      title="About the System"
      lede="DRRAS is the Disaster Response and Resource Allocation System for coordinating what people report, what responders can see, and where aid is sent in Sri Lanka."
    >
      <Section title="What DRRAS is">
        <p>
          DRRAS is a web application for disaster reporting, assistance requests, shelter and resource visibility, donations, and staff coordination. It keeps a shared record so a public caller, an officer, and an administrator are not working from separate notes.
        </p>
      </Section>
      <Section title="Why it was developed">
        <p>
          During a disaster, requests, shelter space, stock, and rescue tasks are easy to lose across phone calls and spreadsheets. DRRAS was built so those records live in one system, with a role for the public, a role for officers, and a role for administrators.
        </p>
      </Section>
      <Section title="Problems it addresses">
        <p>
          The platform is aimed at scattered incident reports, unclear request status, shelter lists that go stale, aid that is hard to trace, and maps that staff and the public cannot both consult. It does not dispatch police, fire, or ambulances, and it does not replace the Disaster Management Centre.
        </p>
      </Section>
      <Section title="How the platform supports response">
        <p>
          Anyone can read alerts, disaster events, zones, shelter lists, and weather, and can submit an assistance request with a location. A signed-in public account can pay by card. Officers and administrators record goods, read donation records, and keep damage reports. Officers maintain operational records. Administrators manage accounts and the deletions the API reserves for them.
        </p>
      </Section>
      <Section title="Who uses it">
        <p>
          Affected people and other public users register, request help, look up shelters, and donate. Officers work the situation, requests, shelters, rescue assignments, inventory, and aid. Administrators do that operational work and also manage user accounts. An administrator does not use the public request-registration form; that account manages the queue and the request map.
        </p>
      </Section>
      <Section title="Technology in the response">
        <p>
          The browser shows a map of disaster, zone, shelter, and weather pins. A request can carry a device GPS point or a point chosen on the map. Staff tools record status changes the server already allows. Decision support and the assistant summarise records that are already in the system. They do not send teams or change those records by themselves.
        </p>
      </Section>
    </Page>
  );
}

export function ObjectivesPage() {
  const objectives = [
    ["Disaster reporting and monitoring", "Disaster events, alerts, and weather stay on shared pages so the situation is visible beyond the operations room. Damage reports stay with officers and administrators."],
    ["Geographical risk assessment", "Zones and the public map show where events, shelters, and weather pins sit. Decision support, for staff, ranks recorded risks."],
    ["Victim and household registration", "Officers register people and households. Public users do not edit those records."],
    ["Emergency request prioritization", "Assistance requests move from pending to assigned, in progress, and completed. Staff set the status the server allows for that step."],
    ["Resource and inventory management", "Officers track stock and locations used for the response. Those operational lists are not part of the public map."],
    ["Rescue team and mission coordination", "Officers record teams and missions and update mission status. The system stores the assignment; it does not radio a team."],
    ["Shelter management", "Shelter lists and the shelters tab show capacity. Public shelter details omit precise coordinates. Staff update occupancy."],
    ["Donation and aid distribution", "Guests are invited to create an account. A public account can pay by card. Officers and administrators record goods and read donation records. Officers record aid packages and each distribution step."],
    ["AI-assisted emergency decision support", "Signed-in users can ask the assistant. Staff can open decision support for risks, priorities, shortages, and allocation advice. Answers describe recorded data. They are not orders."],
    ["Transparency and accountability", "Request, donation, and distribution statuses stay on the record. Administrators control accounts. Deletion of operational records is limited to the administrator API."],
  ];
  return (
    <Page title="Our Objectives" lede="These are the jobs DRRAS is built to support. Each one follows a function that already exists in the application.">
      <ol className="space-y-4">
        {objectives.map(([title, body]) => (
          <li key={title}>
            <h2 className="font-semibold text-slate-900 dark:text-white">{title}</h2>
            <p className="mt-1">{body}</p>
          </li>
        ))}
      </ol>
    </Page>
  );
}

export function PrivacyPage() {
  return (
    <Page
      title="Privacy Policy"
      lede="This policy describes the information the current DRRAS application collects and who can see it. It does not add protections the software does not implement."
    >
      <Section title="Information the platform collects">
        <p>
          Registration asks for a username, email, phone number, and password. An assistance request asks for a contact name, phone number, description, address, district, province, the kind of help, the person’s condition, how many people are affected, and a location. A card donation asks for an amount, currency, and the billing address PayHere requires. The card number, expiry, and security code are entered on PayHere’s page, not in DRRAS. After PayHere confirms the payment, DRRAS stores the amount, currency, card brand when PayHere sends one, the last four digits, and the payment reference. A receipt with those details is emailed to the donor. The full card number and security code are not stored and are not included in the email. Officers record goods and cash donations. Officers and administrators also enter operational records such as households, rescue missions, inventory, and shelter occupancy.
        </p>
      </Section>
      <Section title="Personal information">
        <p>
          Passwords are stored as BCrypt hashes. The browser keeps the signed-in session, including the access token, in session storage for that tab. Signing out, or a rejected token, clears that session. There is no self-service profile editor. An administrator changes username, phone, role, or active status from Accounts.
        </p>
      </Section>
      <Section title="Victim and household information">
        <p>
          Public pages do not list victim names or household records. Officers and administrators can read and update those operational records. A public assistance request still includes the name and phone number the person submits, because responders need a way to reach them.
        </p>
      </Section>
      <Section title="GPS and location">
        <p>
          Device GPS is read only after the person presses “Use device GPS” on a request, or “Use my current location” on the weather card, and the browser allows it. Otherwise the person chooses a point on the map. A clicked point can be sent to the OpenStreetMap Nominatim service to suggest an address. Public shelter lists do not include latitude and longitude. The public map shows pins for disasters, zones, shelters, and weather, without names, phone numbers, or street addresses on those pins. Request locations stay on the staff map. Stock stays on the resources pages.
        </p>
      </Section>
      <Section title="How information is used">
        <p>
          Records are used to show the situation, queue assistance, coordinate shelters and aid, and answer questions from data already stored. The assistant and decision-support narration do not create or update operational records. If a model narrator is configured on the server, it receives the redacted brief the server already prepared, not a separate export of personal files.
        </p>
      </Section>
      <Section title="Access and role-based permissions">
        <p>
          The server enforces three roles: public, officer, and administrator. Hiding a button is not the control. Public callers can read the shared situation and submit a request. Officers work operational records. Administrators manage users and the delete operations the API reserves for that role. A person who opens a staff page without the role is refused.
        </p>
      </Section>
      <Section title="Protection and security">
        <p>
          Sign-in uses a token checked on each request. Logout invalidates the previous token version. The application does not claim certification, encryption-at-rest details, or a public bug-bounty programme beyond what the running server is configured to do.
        </p>
      </Section>
      <Section title="Retention and deletion">
        <p>
          The application does not publish an automatic retention schedule. Administrators can delete accounts and the operational records whose delete API is limited to that role. People cannot erase their own request from a self-service screen.
        </p>
      </Section>
      <Section title="Third-party services">
        <p>
          Maps use OpenStreetMap tiles. Address lookup uses Nominatim. No social-network pixels or analytics keys are configured in this project. Optional model narration runs only when the server is configured for it.
        </p>
      </Section>
      <Section title="Privacy questions">
        <p>
          DRRAS has no privacy inbox and no contact form. Use the <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/contact">Contact</Link> page for that limitation. For an emergency, call the official numbers below instead of waiting on this site.
        </p>
        <PhoneList />
      </Section>
    </Page>
  );
}

export function TermsPage() {
  return (
    <Page
      title="Terms of Service"
      lede="Using DRRAS means using a coordination record for disaster response in Sri Lanka. It is not a substitute for calling the official emergency services."
    >
      <Section title="Acceptance">
        <p>
          Opening the site, creating an account, or sending a request means you accept these terms. If you do not accept them, do not submit information through the application.
        </p>
      </Section>
      <Section title="Purpose and limits">
        <p>
          DRRAS helps people report a need, and helps officers and administrators see shelters, requests, donations, and assignments. Calling 117, 119, 1990, or 110 is still how you reach the Disaster Management Centre, the Police, Suwa Seriya, and fire and rescue. A record in DRRAS does not dispatch those services.
        </p>
      </Section>
      <Section title="Your responsibilities">
        <p>
          Provide information you believe is accurate. Do not file a request as a test during a real emergency. Update the officers you can reach if the situation changes. You are responsible for the account you create and for keeping the password private.
        </p>
      </Section>
      <Section title="Disaster reporting">
        <p>
          Public users submit assistance requests. Officers record disaster events and other operational reports. False or repeated reports waste response time and can be refused or cancelled by staff.
        </p>
      </Section>
      <Section title="Acceptable use">
        <p>
          Do not attempt to access another person’s account, probe the API for data your role cannot see, or upload content that has nothing to do with the response. The server rejects actions the role is not allowed to take.
        </p>
      </Section>
      <Section title="Accounts">
        <p>
          Registration creates a public account. Officers and administrators are assigned by an administrator. The password must be 12 to 100 characters and include a letter and a digit. There is no self-service password reset in this application.
        </p>
      </Section>
      <Section title="Emergency service limitations">
        <p>
          The site can be unreachable, slow, or missing a record. Do not wait on a form, a map, or the assistant when someone is in immediate danger. Use the phone numbers on the <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/help#emergency-guide">emergency guide</Link>.
        </p>
      </Section>
      <Section title="Data and content">
        <p>
          Information you submit may be seen by officers and administrators who need it for the response. Public map pins are limited, but a request you send includes the contact details you typed. See the <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/privacy">Privacy Policy</Link>.
        </p>
      </Section>
      <Section title="Availability">
        <p>
          The service is provided as it is running. Maintenance, connectivity, and official-source outages can interrupt maps, weather, and sign-in. No availability level is promised.
        </p>
      </Section>
      <Section title="Liability">
        <p>
          DRRAS supports coordination. It is not an emergency service, a medical provider, or a guarantee that help will arrive. To the extent the law allows, the operators are not liable for harm that comes from relying on the site instead of the official services, or from records that are incomplete or late.
        </p>
      </Section>
      <Section title="Changes">
        <p>
          These terms can be updated by changing this page. The version shown in the footer identifies the product release, not a separate legal edition.
        </p>
      </Section>
      <Section title="Contact">
        <p>
          There is no terms inbox. Questions about the text can be raised with the team that operates this deployment. Emergencies go to the official numbers, not to this page.
        </p>
      </Section>
    </Page>
  );
}

export function HelpPage() {
  const { hash } = useLocation();
  useEffect(() => {
    const id = hash.replace("#", "");
    if (!id) {
      return;
    }
    const frame = requestAnimationFrame(() => {
      document.getElementById(id)?.scrollIntoView({ block: "start" });
    });
    return () => cancelAnimationFrame(frame);
  }, [hash]);

  return (
    <Page
      title="Help Center"
      lede="These steps follow the screens that exist today. If someone is in danger, call the official service first. DRRAS records and coordinates. It does not answer 117, 119, 1990, or 110."
    >
      <Section title="Register and sign in" id="register">
        <p>
          Open Sign in and choose register. Enter a username, email, phone number, and a password of 12 to 100 characters with a letter and a digit. Registration always creates a public account. After sign-in, the top right shows Admin, Officer, or Public. Open that control to see the username, email, and role for this browser tab.
        </p>
      </Section>
      <Section title="Report a disaster" id="report-disaster">
        <p>
          The <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/operations">Situation</Link> page lists disaster events. Officers record a new event there. Public users read that list. If you need help for people, use Request Help rather than waiting for a new disaster event.
        </p>
      </Section>
      <Section title="Request assistance" id="request-help">
        <p>
          Open <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/victim-requests">Request Help</Link>. Choose the disaster type, the assistance needed, the condition, and the number of people. Add a contact name, phone number, and description. Public requests need a name, a phone number, and an exact point. Officers can record a less precise location. Administrators manage the queue and the map. They do not see the registration form.
        </p>
      </Section>
      <Section title="Share a GPS location" id="gps">
        <p>
          On the request form, press “Use device GPS” and allow the browser prompt, or click the map. The weather card asks only after “Use my current location”. If the browser blocks location, allow Location for this site in the browser settings and turn on the phone’s location services. If Android says another app is drawing over the screen, close that floating app and press the button again. A refused or unavailable location leaves the form usable: choose the point on the map. A clicked point may be looked up through OpenStreetMap Nominatim for an address suggestion.
        </p>
      </Section>
      <Section title="Find shelters" id="shelters">
        <p>
          Open <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/operations?tab=shelters">Find Shelter</Link> for the shelter list and available-shelter search. The dashboard and the map also show shelter pins. Public shelter details do not include precise coordinates.
        </p>
      </Section>
      <Section title="Donations" id="donations">
        <p>
          Guests on <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/donations">Donations</Link> are asked to create an account and sign in. A public account can pay by card. Officers and administrators record goods and see donation records. Officers record aid packages and each later step: dispatch, delivery, and confirmation. Those steps stay separate.
        </p>
      </Section>
      <Section title="Request statuses" id="statuses">
        <p>
          A new public request is pending. Staff may mark it assigned, then in progress, then completed. It can be cancelled from those earlier states. The buttons shown are the transitions the server accepts for the current status.
        </p>
      </Section>
      <Section title="Contact support" id="support">
        <p>
          There is no support inbox inside the application. Read the <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/faqs">FAQs</Link> and the <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/contact">Contact</Link> page. Officers handle operational records after they sign in. Life-safety calls use the numbers in the emergency guide.
        </p>
      </Section>
      <Section title="Emergency guide" id="emergency-guide">
        <p>
          Call the official service that matches the danger. Then, if you can, add a DRRAS request so officers have a written location and a callback number. The assistant is not a dispatcher.
        </p>
        <PhoneList />
        <p>
          Police emergency is 119. The Police Emergency Information Service is 118, which is a different line. Suwa Seriya, 1990, is the island-wide free ambulance. 110 is fire and rescue. DMC’s 24-hour call centre is 117, with the operations-centre numbers listed above.
        </p>
      </Section>
    </Page>
  );
}

export function ContactPage() {
  return (
    <Page
      title="Contact Us"
      lede="DRRAS does not yet have a contact form or a project support email. This page will not pretend a message was sent."
    >
      <Section title="What is missing">
        <p>
          The backend has no endpoint that stores a general enquiry, a technical ticket, or a privacy request. A form here would not reach an operator. When that endpoint exists, this page can submit to it and show the identifier the server returns.
        </p>
      </Section>
      <Section title="General questions">
        <p>
          Use the <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/help">Help Center</Link> and <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/faqs">FAQs</Link> for how registration, requests, shelters, and donations work. The team that deploys this system is the contact for anything those pages do not answer.
        </p>
      </Section>
      <Section title="Technical support">
        <p>
          Sign-in failures, a refused role, and missing records are handled by an administrator through Accounts, or by an officer for operational data. The Account page shows the role stored in this browser. There is no password-reset API.
        </p>
      </Section>
      <Section title="Emergencies">
        <p>
          Do not use this page for a fire, a medical emergency, a crime, or an active disaster. Call the service below. Official DMC addresses published by the Centre are info@dmc.gov.lk and eoc@dmc.gov.lk. Those belong to the Disaster Management Centre, not to DRRAS.
        </p>
        <PhoneList />
      </Section>
    </Page>
  );
}

const faqs: Array<{ group: string; items: Array<[string, string]> }> = [
  {
    group: "General",
    items: [
      ["What is DRRAS?", "It is the web system for disaster assistance requests, situation records, shelters, donations, and staff coordination in Sri Lanka."],
      ["Does DRRAS replace 117, 119, 1990, or 110?", "No. Call those services for an emergency. DRRAS keeps a coordination record. It does not dispatch them."],
      ["Which roles exist?", "Public, officer, and administrator. Registration creates a public account. An administrator assigns the other roles."],
    ],
  },
  {
    group: "Disaster reporting",
    items: [
      ["Where do I see disaster events?", "Open Situation. The list is public. Creating an event is an officer action on that page."],
      ["Where are alerts and weather?", "Alerts and Weather are available to everyone. Officers reach them from More in the header."],
    ],
  },
  {
    group: "Emergency assistance",
    items: [
      ["Can I request help without an account?", "Yes. Request Help accepts a public submission with a name, phone number, description, and an exact location."],
      ["Why can’t an administrator see the request form?", "That account manages the queue and the request map. Public users and officers still register requests."],
      ["What do the statuses mean?", "Pending, assigned, in progress, and completed follow that order. Cancelled is allowed from the earlier states. Staff only see the next status the server accepts."],
    ],
  },
  {
    group: "Victim registration",
    items: [
      ["Can the public register a household?", "No. Household and victim records are officer and administrator work. The public path is the assistance request."],
      ["Who can see a victim’s location?", "Staff views include it. The public map does not add victim pins."],
    ],
  },
  {
    group: "Shelters",
    items: [
      ["How do I find a shelter?", "Use Find Shelter, or the shelters tab on Situation. The map shows shelter pins."],
      ["Why is there no street coordinate on the public shelter card?", "Public shelter details are redacted. Staff see the operational record."],
    ],
  },
  {
    group: "Donations",
    items: [
      ["Do I need an account to donate?", "Yes. Create a public account and sign in, then pay by card. Officers and administrators record goods and see donation records."],
      ["Does a donation mark aid as delivered?", "No. Dispatch, delivery, and confirmation are later officer steps."],
    ],
  },
  {
    group: "Resource allocation",
    items: [
      ["Who moves stock and rescue missions?", "Officers. Resources, Aid, and Decisions are staff pages, opened from More."],
      ["Will the assistant assign a team?", "No. The assistant and decision support describe recorded information. A person still changes the status."],
    ],
  },
  {
    group: "Account and security",
    items: [
      ["Where is my session kept?", "In session storage for this browser tab. Sign out clears it. The server also rejects a token after logout."],
      ["Can I edit my own profile?", "No. An administrator updates the account. There is no self-service profile or password-reset endpoint."],
      ["What is the password rule?", "12 to 100 characters, with at least one letter and one digit."],
    ],
  },
  {
    group: "Technical support",
    items: [
      ["I see Access denied.", "The page exists, and the signed-in role cannot open it. Sign in with an officer or administrator account if the work is operational."],
      ["The map failed to load.", "The public map needs the API and OpenStreetMap tiles. Use Retry on the dashboard card, and call the official number if the need is urgent."],
      ["Can I file a ticket here?", "Not yet. Report an Issue explains that no submission endpoint exists."],
    ],
  },
];

export function FaqPage() {
  return (
    <Page title="FAQs" lede="Answers match the current application. They do not describe a feature that is not in the system.">
      {faqs.map((group) => (
        <section key={group.group}>
          <h2 className="text-lg font-semibold text-slate-900 dark:text-white">{group.group}</h2>
          <div className="mt-3 space-y-2">
            {group.items.map(([question, answer]) => (
              <details key={question} className="rounded-xl border border-slate-200 bg-white px-4 py-3 dark:border-slate-800 dark:bg-slate-900">
                <summary className="cursor-pointer font-medium text-slate-900 dark:text-white">{question}</summary>
                <p className="mt-2 text-slate-600 dark:text-slate-300">{answer}</p>
              </details>
            ))}
          </div>
        </section>
      ))}
    </Page>
  );
}

export function ReportIssuePage() {
  return (
    <Page
      title="Report an Issue"
      lede="The application does not yet accept an issue report. Nothing typed on this page is stored or sent."
    >
      <Section title="Current limitation">
        <p>
          There is no issue, feedback, or ticket endpoint in the backend. A form with a success message would be false. This page is the honest destination for the footer link until that API exists.
        </p>
        <p>
          A future endpoint would need to accept a summary, what you were doing, and whether you were signed in, then return an identifier. The page should show that identifier and nothing that claims success before the server responds.
        </p>
      </Section>
      <Section title="What to do now">
        <p>
          For how a screen works, use the <Link className="font-semibold text-blue-700 underline-offset-2 hover:underline dark:text-sky-300" to="/help">Help Center</Link>. For account and access problems, an administrator uses Accounts. For danger to life, call the official numbers. Do not file that through DRRAS.
        </p>
        <PhoneList />
      </Section>
    </Page>
  );
}
