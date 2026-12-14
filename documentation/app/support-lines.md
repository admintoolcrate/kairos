# Built-in support lines

`engine/CrisisLines.kt` holds a support line and the emergency number for 21 countries.
The person's own line always wins, and an unknown country falls back to 112 and asks for a line.
Within a country, `CrisisLines.byLanguage` can choose a line by the phone's language.

**Check every entry before each release**, against the service's own site, and record the date here.
Numbers and hours change.

## Last check: 14 December 2026

Every number was checked on the service's own website, or on a government page where the service
has none of its own (not by calling). **All 22 numbers matched.** Hours are noted where a line isn't
open around the clock: the app doesn't show hours, so a person may reach a line that's closed. The
Call page always shows the emergency number as well.

| Country | Line shown | Number | Emergency | Notes and official source |
|---|---|---|---|---|
| US | 988 Suicide & Crisis Lifeline | 988 | 911 | 24/7, free, call or text. [SAMHSA](https://www.samhsa.gov/mental-health/988/key-messages) |
| CA | 9-8-8 Suicide Crisis Helpline | 988 | 911 | 24/7, call or text, English and French. [988.ca](https://988.ca/about) |
| GB | Samaritans | 116 123 | 999 | 24/7, free from any phone. [Samaritans](https://www.samaritans.org/how-we-can-help/contact-samaritan/) |
| IE | Samaritans | 116 123 | 112 | 24/7, free; same service covers the UK and Ireland (999 also works in Ireland). Same source |
| AU | Lifeline | 13 11 14 | 000 | 24/7. [Lifeline](https://www.lifeline.org.au/131114) |
| NZ | Need to talk? 1737 | 1737 | 111 | 24/7, free call or text. [1737](https://www.1737.org.nz/how-1737-works) |
| DE | TelefonSeelsorge | 0800 111 0 111 | 112 | Day and night, free; also 0800 111 0 222 and 116 123. [TelefonSeelsorge](https://www.telefonseelsorge.de/telefon/) |
| AT | Telefonseelsorge | 142 | 112 | Daily 0–24. [gesundheit.gv.at](https://www.gesundheit.gv.at/leben/suizidpraevention/betroffene/krisentelefonnummern.html) |
| CH | Die Dargebotene Hand / La Main Tendue (fr) / Telefono Amico (it) | 143 | 112 | Day and night in German, French and Italian; English on 0800 143 000, 18:00–23:00. [143.ch](https://www.143.ch/en/simple-english/), [143.ch/fr](https://www.143.ch/fr/) |
| FR | 3114 Prévention du suicide | 3114 | 112 | 24/7, free, mainland and overseas. [info.gouv.fr](https://www.info.gouv.fr/actualite/3114-le-numero-national-de-prevention-du-suicide) |
| BE (nl and others) | Zelfmoordlijn 1813 | 1813 | 112 | 24/7, free and anonymous, in Dutch. [zelfmoord1813.be](https://www.zelfmoord1813.be/) |
| BE (fr) | Centre de Prévention du Suicide | 0800 32 123 | 112 | 24/7, free and anonymous, in French. [preventionsuicide.be](https://www.preventionsuicide.be/la-ligne-decoute-0800-32-123) |
| NL | 113 Zelfmoordpreventie | 113 | 112 | 24/7. 113 costs a normal call and shows on the bill; 0800-0113 is free and anonymous. [113.nl](https://www.113.nl/actueel/113-zelfmoordpreventie-bereikbaar-113-en-gratis-0800-0113) |
| ES | Línea 024 | 024 | 112 | 24/7, free. [Ministerio de Sanidad](https://www.sanidad.gob.es/linea024/) |
| PT | SOS Voz Amiga | 213 544 545 | 112 | **Not 24/7:** daily 15:30–00:30; also 912 802 669 and 963 524 660. [SOS Voz Amiga](https://www.sosvozamiga.org/en/contactos) |
| IT | Telefono Amico | 02 2327 2327 | 112 | **Not 24/7:** daily 10:00–24:00 (the service's own page; some press reports differ). [Telefono Amico](https://www.telefonoamico.it/le-modalita-di-intervento/) |
| SE | Självmordslinjen | 90101 | 112 | 24/7; free apart from the operator's connection fee; can't be called from abroad. [Mind](https://mind.se/stod-kunskap/prata-eller-chatta-med-volontar/sjalvmordslinjen/) |
| NO | Mental Helse | 116 123 | 112 | 24/7. Norway's medical emergency number is 113 (112 is police). [helsenorge.no](https://helsenorge.no/en/psykisk-helse/do-you-need-someone-to-talk-to) |
| DK | Livslinien | 70 201 201 | 112 | **Not 24/7:** daily 09:00–05:00. [Livslinien](https://www.livslinien.dk/raadgivning/telefonraadgivning) |
| FI | MIELI Kriisipuhelin | 09 2525 0111 | 112 | 24/7 in Finnish; Swedish line 09 2525 0112 on weekday daytimes and evenings only. [MIELI](https://mieli.fi/mieli-ry/organisaatio/tietoakriisipuhelimesta/) |
| IN | Tele-MANAS | 14416 | 112 | 24/7, free; also 1800-89-14416. [PIB](https://pib.gov.in/PressReleasePage.aspx?PRID=1919200) |
| ZA | SADAG | 0800 567 567 | 112 | Suicide Crisis Helpline, 24 hours, toll-free. [SADAG](https://www.sadag.org/) |

## Hours and costs (decided 14 December 2026)

The app doesn't list each line's hours or call costs: they change, and a long list doesn't help
someone in a hard moment. Instead the Call page says once, under the line, "Support lines have their
own hours and call costs.", and the emergency number is always shown below it. The Support line
settings page and the website FAQ say the same. Keep the table above current for maintainers.

- Netherlands: the line stays 113 (the number people know); 0800-0113 is the free alternative.
- Norway: 112 is shown as the emergency number. It reaches emergency services from any phone;
  113 is Norway's direct medical number.
- Before each release, a call-free check on each service's own site, as above.
