# Telegram Bot with Spring AI + MCP + OpenAI

##  Description

Ce projet est un chatbot Telegram développé avec Spring Boot et Spring AI.
Il utilise l'API OpenAI (GPT-4o) pour générer des réponses intelligentes
et intègre un serveur MCP pour exposer des outils (tools) liés aux employés.

Le bot peut :
- ✅ Répondre à des questions textuelles
- ✅ Analyser des images envoyées par l’utilisateur
- ❌ Répondre "Je ne sais pas" hors contexte RH

---

##  Architecture

Utilisateur Telegram  
⬇  
Telegram Bot (Spring Boot)  
⬇  
Spring AI (ChatClient)  
⬇  
OpenAI GPT-4o (multimodal)  
⬇  
MCP Server (Tools RH)

---

## Technologies utilisées

- Java 21
- Spring Boot
- Spring AI
- OpenAI API (gpt-4o)
- Telegram Bot API
- MCP (Model Context Protocol)

---

## Configuration

### Définir les variables d’environnement

Windows PowerShell :

```powershell
setx OPENAI_API_KEY "your_openai_key"
setx TELEGRAM_API_KEY "your_telegram_api-key"
```

Redémarrer IntelliJ après.

Lancer le projet :
-  Démarrer le serveur MCP.
-  Démarrer l’application Telegram Bot
-  Tester sur Telegram

📸 Résultats
Réponse aux textes

<img src="imgs/reponseadestextes.png">

Réponse aux images

<img src="imgs/reponseadesimages.png"> 