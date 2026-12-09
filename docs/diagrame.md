# Diagrame – Internship Assistant

## 1. Diagrama bloc (arhitectura)

```mermaid
flowchart LR
  subgraph Clienti["Clienți"]
    Web["Site React<br/>(Vite + Tailwind)"]
    Mobile["Aplicație mobilă<br/>(Expo / React Native)"]
  end

  subgraph Server["Server Spring Boot (Java 25)"]
    Ctrl["Controllere REST"]
    Svc["Servicii<br/>(logică, automat de stări)"]
    Repo["Repository-uri JPA"]
    WS["WebSocket<br/>/ws/notifications"]
    AI["Client AI<br/>(interfața AiClient)"]
  end

  DB[("PostgreSQL 17<br/>11 tabele")]
  Gemini["Gemini API<br/>(Google)"]

  Web -->|"HTTP + JSON"| Ctrl
  Mobile -->|"HTTP + JSON"| Ctrl
  Ctrl --> Svc
  Svc --> Repo
  Repo --> DB
  Svc --> AI
  AI -->|"HTTPS"| Gemini
  Svc --> WS
  WS -.->|"notificări live"| Web
  WS -.->|"notificări live"| Mobile
```

## 2. Diagrama use-case

```mermaid
flowchart LR
  U(["Utilizator"])
  G(["Gemini (AI)"])

  subgraph Sistem["Internship Assistant"]
    UC1(["Vede joburile potrivite<br/>cu procent de potrivire"])
    UC2(["Caută și filtrează joburi"])
    UC3(["Vede detaliile unui job"])
    UC4(["Salvează un job<br/>în aplicațiile sale"])
    UC5(["Mută aplicația între etape<br/>(Kanban)"])
    UC6(["Adaugă un anunț<br/>lipind textul"])
    UC7(["Cere analiza AI<br/>a potrivirii"])
    UC8(["Primește notificări live"])
    UC9(["Folosește aplicația mobilă"])
  end

  U --> UC1
  U --> UC2
  U --> UC3
  U --> UC4
  U --> UC5
  U --> UC6
  U --> UC7
  U --> UC8
  U --> UC9
  UC6 --> G
  UC7 --> G
```

## 3. Diagrama de secvență – mutarea unei aplicații în etapa „Interviu”

```mermaid
sequenceDiagram
  actor U as Utilizator
  participant W as Site React
  participant C as ApplicationController
  participant S as ApplicationService
  participant N as NotificationService
  participant DB as PostgreSQL
  participant WS as WebSocket
  participant M as Aplicație mobilă

  U->>W: apasă butonul "→ Interviu"
  W->>C: PATCH /api/applications/id/stage, stage = INTERVIEW
  C->>S: changeStage(id, INTERVIEW)
  S->>DB: citește aplicația
  DB-->>S: aplicația (etapa APPLIED)
  S->>S: verifică regula de tranziție (automat de stări)
  alt tranziție permisă
    S->>DB: salvează noua etapă
    S->>N: notify(user, job, mesaj)
    N->>DB: salvează notificarea
    N->>WS: sendToUser(userId, JSON)
    WS-->>W: notificare live
    WS-->>M: notificare live
    S-->>C: aplicația actualizată
    C-->>W: 200 OK
  else tranziție interzisă
    S-->>C: IllegalStateException
    C-->>W: 409 + mesajul de eroare
  end
  W-->>U: actualizează coloanele și clopoțelul
```

## 4. (Bonus) Diagrama de secvență – extragerea unui anunț cu AI

```mermaid
sequenceDiagram
  actor U as Utilizator
  participant W as Site React
  participant C as AiController
  participant A as AiService
  participant G as GeminiClient
  participant API as Gemini API
  participant DB as PostgreSQL
  participant N as NotificationService

  U->>W: lipește textul anunțului și apasă "Extrage cu AI"
  W->>C: POST /api/jobs/extract
  C->>A: extractAndCreateJob(text)
  A->>G: askForJson(prompt, text)
  G->>API: generateContent
  alt Google răspunde
    API-->>G: JSON cu titlu, firmă, oraș, skill-uri
    G-->>A: JSON
    A->>DB: creează firma (dacă lipsește) și jobul
    A->>N: anunță utilizatorii potriviți
    A-->>C: jobul creat
    C-->>W: 201 Created
  else Google e supraîncărcat (503)
    G->>G: reîncearcă de maxim 3 ori
    G-->>A: eroare
    A-->>C: eroare
    C-->>W: mesaj de eroare
  end
```
