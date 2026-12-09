# Built-in support lines

`engine/CrisisLines.kt` holds a free support line and the emergency number for 21 countries.
The person's own line always wins, and an unknown country falls back to 112 and asks for a line.
Within a country, `CrisisLines.byLanguage` can choose a line by the phone's language.

**Check every entry before each release**, against the service's own site, and record the date here.
Numbers and hours change.

## Last check: 9 December 2026

Checked by web search against official and directory sources (not by calling). All numbers matched.
Hours are noted where a line isn't open around the clock: the app doesn't show hours, so a person
may reach a line that's closed. Consider saying "check its hours" in Settings if that matters.

| Country | Line shown | Number | Emergency | Notes and sources |
|---|---|---|---|---|
| US | 988 Suicide & Crisis Lifeline | 988 | 911 | 24/7, call or text. [SAMHSA](https://www.samhsa.gov/mental-health/988/key-messages) |
| CA | 9-8-8 Suicide Crisis Helpline | 988 | 911 | 24/7, call or text, English and French. [988.ca](https://988.ca/about) |
| GB | Samaritans | 116 123 | 999 | 24/7, free. [Wikipedia list](https://en.wikipedia.org/wiki/List_of_suicide_crisis_lines) |
| IE | Samaritans | 116 123 | 112 | 24/7, free (999 also works in Ireland). Same source |
| AU | Lifeline | 13 11 14 | 000 | 24/7. [Better Health (Vic)](https://www.betterhealth.vic.gov.au/health/ServicesAndSupport/counselling-online-and-phone-support-for-mental-illness) |
| NZ | Need to talk? 1737 | 1737 | 111 | Free call or text, any time. [Healthy Food](https://www.healthyfood.com/?p=561165) (1737.org.nz is the official site) |
| DE | TelefonSeelsorge | 0800 111 0 111 | 112 | 24/7, free; also 0800 111 0 222 and 116 123. [Familienportal](https://familienportal.de/familienportal/lebenslagen/krise-und-konflikt/krisetelefone-anlaufstellen) |
| AT | Telefonseelsorge | 142 | 112 | 24/7, free, on the official list of emergency numbers. [gesundheit.gv.at](https://www.gesundheit.gv.at/leben/suizidpraevention/betroffene/krisentelefonnummern.html) |
| CH | Die Dargebotene Hand / La Main Tendue (fr) / Telefono Amico (it) | 143 | 112 | 24/7, free, every national language. [local.ch](https://www.local.ch/en/d/emergency-psychology/die-dargebotene-hand-la-main-tenue-telefono-amico-wpSSY_oP4J8yyasVD4NpwA) |
| FR | 3114 Prévention du suicide | 3114 | 112 | 24/7, free. [info.gouv.fr](https://www.info.gouv.fr/actualite/3114-le-numero-national-de-prevention-du-suicide) |
| BE (nl and others) | Zelfmoordlijn 1813 | 1813 | 112 | Free, in Dutch. [Brussels Times](https://www.brusselstimes.com/1952875/belgiums-centre-for-suicide-prevention-calls-for-volunteers) |
| BE (fr) | Centre de Prévention du Suicide | 0800 32 123 | 112 | 24/7, free, in French. Added 9 December. [Find A Helpline](https://findahelpline.com/organizations/centre-de-prevention-du-suicide) |
| NL | 113 Zelfmoordpreventie | 113 | 112 | 24/7; 0800-0113 is the free alternative. [Telecompaper](https://www.telecompaper.com/nieuws/113-zelfmoordpreventie-bereikbaar-via-113-en-gratis-via-0800-0113--1345493) |
| ES | Línea 024 | 024 | 112 | 24/7, free. [Ministerio de Sanidad](https://www.sanidad.gob.es/linea024/) |
| PT | SOS Voz Amiga | 213 544 545 | 112 | **Not 24/7:** daily 15:30–00:30; also 912 802 669 and 963 524 660. [SNS Saúde Mental](https://saudemental.min-saude.pt/linhas-de-crise/) |
| IT | Telefono Amico | 02 2327 2327 | 112 | Hours have changed over time (9:00–24:00 from 2024; reported 24/7 from September 2026). [telefonoamico.it](https://www.telefonoamico.it/z_site2021/wp-content/uploads/CS_2024_PrevenzioneSuicidio.pdf) |
| SE | Självmordslinjen | 90101 | 112 | Run by Mind; sources disagree on 24/7 or 06:00–24:00. [Mind](https://mind.se/en/are-you-experiencing-suicidal-thoughts/) |
| NO | Mental Helse | 116 123 | 112 | 24/7, free (113 for medical emergencies). [helsenorge.no](https://helsenorge.no/en/psykisk-helse/do-you-need-someone-to-talk-to) |
| DK | Livslinien | 70 201 201 | 112 | **Not 24/7:** daily 11:00–05:00. [UNHCR Denmark](https://help.unhcr.org/denmark/where-to-find-help-in-denmark/helplines/) |
| FI | MIELI Kriisipuhelin | 09 2525 0111 | 112 | 24/7 Finnish line; Swedish 09 2525 0112. [OPH](https://www.oph.fi/fi/oppimateriaali/kouluikaisten-terveyden-polku/henkinen-ja-sosiaalinen-hyvinvointi/auttajatahoja) |
| IN | Tele-MANAS | 14416 | 112 | 24/7, free; also 1-800-891-4416. [PIB](https://pib.gov.in/PressReleasePage.aspx?PRID=1919200) |
| ZA | SADAG | 0800 567 567 | 112 | Suicide Crisis Helpline, 24/7, toll-free. [SADAG](https://www.sadag.org/) |

## Open questions for the owner

- Portugal and Denmark aren't open at night, and Italy's and Sweden's hours are unclear. The Call
  page always shows emergency services as well. Is that enough, or should the support line's name
  carry its hours?
- Before release, a call-free check on each service's own site (some sources above are directories).
