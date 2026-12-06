"""Translated Play listings for Mirrora. Run to check Play's length limits and regenerate
listing-translations.md. Play language codes are the dictionary keys."""

TM = {
    "de-DE": "AirPlay, iPhone, iPad und Mac sind Marken von Apple Inc., eingetragen in den USA und anderen Ländern. Mirrora ist eine unabhängige App von Ranova Labs und steht in keiner Verbindung zu Apple Inc. und wird von Apple weder gesponsert noch unterstützt.",
    "es-ES": "AirPlay, iPhone, iPad y Mac son marcas comerciales de Apple Inc., registradas en EE. UU. y otros países. Mirrora es una aplicación independiente de Ranova Labs y no está afiliada, patrocinada ni respaldada por Apple Inc.",
    "es-419": "AirPlay, iPhone, iPad y Mac son marcas comerciales de Apple Inc., registradas en EE. UU. y otros países. Mirrora es una app independiente de Ranova Labs y no está afiliada, patrocinada ni respaldada por Apple Inc.",
    "fr-FR": "AirPlay, iPhone, iPad et Mac sont des marques d'Apple Inc., déposées aux États-Unis et dans d'autres pays. Mirrora est une application indépendante de Ranova Labs, sans lien avec Apple Inc., qui ne la parraine ni ne l'approuve.",
    "pt-BR": "AirPlay, iPhone, iPad e Mac são marcas registradas da Apple Inc. nos EUA e em outros países. O Mirrora é um app independente da Ranova Labs e não é afiliado, patrocinado nem endossado pela Apple Inc.",
    "hi-IN": "AirPlay, iPhone, iPad और Mac, Apple Inc. के ट्रेडमार्क हैं, जो अमेरिका और दूसरे देशों में रजिस्टर्ड हैं। Mirrora, Ranova Labs का एक स्वतंत्र ऐप है और Apple Inc. से जुड़ा, प्रायोजित या समर्थित नहीं है।",
}

L = {}

L["de-DE"] = dict(
    title="Mirrora: Bildschirm auf den TV",
    short="Bildschirm von iPhone, iPad oder Mac auf dem TV zeigen. Open Source, ohne Konto.",
    full="""Kein Abo. Keine Bezahlfunktionen. Alles ist kostenlos, und das bleibt so.

Nicht „vorerst gratis“. Nicht „gratis bis zum Ende der Testphase“. Gratis wie der Einschaltknopf der Fernbedienung, und zwar dauerhaft.

Mirrora macht deinen Android TV oder Google TV zu einem Empfänger für die AirPlay-Bildschirmsynchronisierung, also für die Taste „Bildschirmsynchronisierung“, die schon im Kontrollzentrum deines iPhone, iPad und Mac wartet.

Kontrollzentrum öffnen. Bildschirmsynchronisierung tippen. Fernseher wählen. Das war die ganze Anleitung.

DIE RECHNUNG, AUFGESCHLÜSSELT
• Preis: 0, in jeder Währung
• Abo: keins
• Testphase endet: nie
• „Pro“-Version: gibt es nicht
• Werbung: keine, auch keine kleine
• Wasserzeichen und Zeitlimits: Fehlanzeige
• Konto, Anmeldung, E-Mail-Adresse: nicht nötig
• Summe: immer noch 0

WAS DU DAFÜR BEKOMMST
• Dein ganzer Bildschirm auf dem TV: Fotos, Videos, Apps, Präsentationen und Spiele
• Urlaubsfotos für das ganze Sofa, nicht nur für die Person mit dem Handy
• Musik vom iPhone über die Lautsprecher des Fernsehers
• Handy quer halten für Vollbild; Hochformat sitzt ordentlich in der Mitte
• Flüssige Wiedergabe mit dem Hardware-Videodecoder deines Fernsehers
• Immer bereit: startet mit dem TV und wartet leise im Hintergrund
• Erscheint, wenn du spiegelst, und tritt beiseite, wenn du aufhörst
• Privat von Grund auf: nichts wird aufgezeichnet oder verlässt dein Heimnetz
• Gib deinem TV einen Namen, wie er im Kontrollzentrum erscheinen soll
• Auf Wunsch fragt der TV, bevor ein neues Gerät seinen Bildschirm zeigt
• Bildschirm füllen, wenn du keine schwarzen Balken sehen willst

WARUM „FÜR IMMER GRATIS“ MEHR IST ALS EIN VERSPRECHEN
Versprechen kann man brechen. Lizenzen sind hartnäckiger. Mirrora ist Open Source unter der GNU GPL v3, und jede Zeile ist öffentlich auf github.com/RanovaLabs/mirrora. Jeder kann den Code lesen, bauen und teilen, und weil Mirrora auf anderer GPL-Software aufbaut, kann daraus nie eine geschlossene Bezahl-App werden. Gratis ist hier kein Einführungsangebot. Es steckt im Fundament.

GUT ZU WISSEN
• Apple-Gerät und Fernseher müssen im selben WLAN sein.
• Wähle „Erlauben“, wenn Mirrora fragt, ob es über anderen Apps einblenden darf, damit das Spiegeln von selbst erscheint.
• Netflix, Apple TV+ und einige andere Dienste sperren ihre Videos für die Bildschirmsynchronisierung. Das ist deren Kopierschutz, und keine Spiegel-App kann daran etwas ändern.

EINEN FEHLER GEFUNDEN? SAG UNS BESCHEID
Mirrora kommt von einem kleinen Studio, und jede Meldung wird gelesen. Wenn etwas auf deinem Fernseher nicht klappt, schreib an ranovalabs@icloud.com oder eröffne ein Issue auf github.com/RanovaLabs/mirrora/issues. Nenn uns dein TV-Modell und was der Mirrora-Bildschirm anzeigt, dann kümmern wir uns darum.

Hilfe und Tipps: ranovalabs.github.io/mirrora/support.html
""",
    notes="""• Behoben: Musik und Ton beim Spiegeln konnten nach einigen Minuten verstummen
• Besserer Ton in vollen WLANs: verlorene Pakete führen nicht mehr zu Knacksern oder Aussetzern
• Fällt dein Handy aus dem WLAN, kehrt der TV von selbst zum Startbildschirm zurück
• Neue Einstellungen: TV umbenennen, vor neuen Geräten fragen, Bildschirm füllen
• Jetzt auf Deutsch, Spanisch, Französisch, Portugiesisch (Brasilien) und Hindi""",
)

_es_full = """Sin suscripción. Sin funciones de pago. Todo es gratis, y siempre lo será.

No es gratis por ahora. No es gratis hasta que acabe la prueba. Es gratis como el botón de encendido del mando, y así se queda.

Mirrora convierte tu Android TV o Google TV en un receptor compatible con la duplicación de pantalla de AirPlay, el botón Duplicar pantalla que ya te espera en el Centro de control de tu iPhone, iPad y Mac.

Abre el Centro de control. Toca Duplicar pantalla. Elige tu televisor. Ese es todo el tutorial.

LA CUENTA, DETALLADA
• Precio: 0, en cualquier moneda
• Suscripción: ninguna
• La prueba gratis termina: nunca
• Versión «Pro»: no existe
• Anuncios: ninguno, ni siquiera pequeños
• Marcas de agua y límites de tiempo: ausentes
• Cuenta, registro, correo electrónico: no hacen falta
• Total: sigue siendo 0

LO QUE OBTIENES A CAMBIO
• Toda tu pantalla en el televisor: fotos, vídeos, apps, presentaciones y juegos
• Las fotos de las vacaciones para todo el sofá, no solo para quien tiene el móvil
• Música del iPhone por los altavoces del televisor
• Gira el móvil para verlo a pantalla completa; en vertical queda bien centrado
• Reproducción fluida con el decodificador de vídeo por hardware de tu televisor
• Siempre listo: arranca con el televisor y espera en segundo plano
• Aparece cuando empiezas a duplicar y se aparta cuando terminas
• Privado por diseño: nada se graba ni sale de tu red doméstica
• Ponle nombre a tu televisor: elige cómo aparece en el Centro de control
• Si quieres, el televisor pregunta antes de que un dispositivo nuevo muestre su pantalla
• Llena la pantalla si prefieres no ver franjas negras

POR QUÉ «GRATIS PARA SIEMPRE» ES MÁS QUE UNA PROMESA
Las promesas se pueden romper. Las licencias, no tan fácilmente. Mirrora es código abierto bajo la GNU GPL v3, y cada línea es pública en github.com/RanovaLabs/mirrora. Cualquiera puede leerlo, compilarlo y compartirlo, y como se basa en otro software GPL, nunca podrá convertirse en una app cerrada y de pago. Aquí lo gratis no es una oferta de lanzamiento. Está en los cimientos.

BUENO SABERLO
• Tu dispositivo Apple y el televisor deben estar en la misma red wifi.
• Elige «Permitir» cuando Mirrora pida mostrarse sobre otras aplicaciones, para que la duplicación aparezca sola.
• Netflix, Apple TV+ y otros servicios bloquean la duplicación de sus vídeos. Es su protección anticopia y ninguna app de duplicación puede evitarla.

¿HAS ENCONTRADO UN ERROR? CUÉNTANOSLO
Mirrora lo hace un estudio pequeño y leemos todos los avisos. Si algo no funciona en tu televisor, escribe a ranovalabs@icloud.com o abre una incidencia en github.com/RanovaLabs/mirrora/issues. Dinos el modelo de tu televisor y lo que muestra la pantalla de Mirrora, y lo arreglaremos.

Ayuda y consejos: ranovalabs.github.io/mirrora/support.html
"""

_es_notes = """• Corregido: la música y el audio de la duplicación podían silenciarse tras unos minutos
• Mejor sonido con wifi saturada: los paquetes perdidos ya no causan chasquidos ni cortes
• Si el móvil se desconecta de la wifi, el televisor vuelve solo a la pantalla de inicio
• Nuevos ajustes: cambiar el nombre del TV, preguntar antes de conectar, llenar la pantalla
• Ahora en alemán, español, francés, portugués (Brasil) e hindi"""

L["es-ES"] = dict(
    title="Mirrora: duplicar pantalla TV",
    short="Tu iPhone, iPad o Mac en la pantalla del televisor. Código abierto, sin cuenta.",
    full=_es_full,
    notes=_es_notes,
)

L["es-419"] = dict(
    title="Mirrora: duplicar pantalla TV",
    short="Tu iPhone, iPad o Mac en la pantalla de la tele. Código abierto, sin cuenta.",
    full=_es_full.replace("vídeo", "video").replace("Vídeo", "Video").replace("del mando", "del control remoto")
        .replace("el móvil", "el celular").replace("del móvil", "del celular").replace("Gira el móvil", "Gira el celular")
        .replace("red wifi", "red Wi-Fi"),
    notes=_es_notes.replace("el móvil", "el celular").replace("wifi", "Wi-Fi"),
)

L["fr-FR"] = dict(
    title="Mirrora : recopie écran TV",
    short="L'écran de votre iPhone, iPad ou Mac sur la TV. Open source, sans compte.",
    full="""Sans abonnement. Sans fonctions payantes. Tout est gratuit, et ça le restera.

Pas gratuit pour l'instant. Pas gratuit jusqu'à la fin de l'essai. Gratuit comme le bouton marche de la télécommande, et pour de bon.

Mirrora transforme votre Android TV ou Google TV en récepteur compatible avec la recopie de l'écran AirPlay, le bouton Recopie de l'écran qui vous attend déjà dans le Centre de contrôle de votre iPhone, iPad et Mac.

Ouvrez le Centre de contrôle. Touchez Recopie de l'écran. Choisissez votre TV. C'est tout le tutoriel.

L'ADDITION, EN DÉTAIL
• Prix : 0, dans toutes les devises
• Abonnement : aucun
• Fin de l'essai gratuit : jamais
• Version « Pro » : n'existe pas
• Publicités : aucune, même petite
• Filigranes et limites de temps : absents
• Compte, inscription, adresse e-mail : inutiles
• Total : toujours 0

CE QUE VOUS OBTENEZ
• Tout votre écran sur la TV : photos, vidéos, applis, présentations et jeux
• Les photos de vacances pour tout le canapé, pas seulement pour qui tient le téléphone
• La musique de l'iPhone dans les haut-parleurs de la TV
• Tournez le téléphone pour le plein écran ; le format portrait reste bien centré
• Lecture fluide grâce au décodeur vidéo matériel de votre TV
• Toujours prêt : démarre avec la TV et patiente en arrière-plan
• Apparaît quand vous lancez la recopie, s'efface quand vous arrêtez
• Privé par conception : rien n'est enregistré ni ne quitte votre réseau domestique
• Donnez un nom à votre TV, tel qu'il apparaît dans le Centre de contrôle
• Si vous le souhaitez, la TV demande avant qu'un nouvel appareil affiche son écran
• Remplissez l'écran si vous préférez ne pas voir de bandes noires

POURQUOI « GRATUIT POUR TOUJOURS » EST PLUS QU'UNE PROMESSE
Une promesse peut se rompre. Une licence, beaucoup moins. Mirrora est open source sous licence GNU GPL v3, et chaque ligne est publique sur github.com/RanovaLabs/mirrora. Chacun peut la lire, la compiler et la partager, et comme elle repose sur d'autres logiciels GPL, elle ne pourra jamais devenir une appli fermée et payante. Ici, la gratuité n'est pas une offre de lancement. Elle est coulée dans les fondations.

BON À SAVOIR
• Votre appareil Apple et la TV doivent être sur le même réseau Wi-Fi.
• Choisissez « Autoriser » quand Mirrora demande à s'afficher par-dessus d'autres applis, pour que la recopie apparaisse toute seule.
• Netflix, Apple TV+ et d'autres services bloquent la recopie de leurs vidéos. C'est leur protection contre la copie, et aucune appli de recopie n'y peut rien.

UN BUG ? DITES-LE-NOUS
Mirrora est conçue par un petit studio, et chaque signalement est lu. Si quelque chose ne marche pas sur votre TV, écrivez à ranovalabs@icloud.com ou ouvrez un ticket sur github.com/RanovaLabs/mirrora/issues. Indiquez le modèle de votre TV et ce qu'affiche l'écran de Mirrora, et nous corrigerons.

Aide et conseils : ranovalabs.github.io/mirrora/support.html
""",
    notes="""• Corrigé : la musique et le son de la recopie pouvaient se couper après quelques minutes
• Meilleur son sur un Wi-Fi chargé : les paquets perdus ne provoquent plus de clics ni de coupures
• Si votre téléphone quitte le Wi-Fi, la TV revient d'elle-même à l'écran d'accueil
• Nouveaux réglages : renommer la TV, demander avant une connexion, remplir l'écran
• Désormais en allemand, espagnol, français, portugais (Brésil) et hindi""",
)

L["pt-BR"] = dict(
    title="Mirrora: espelhar tela na TV",
    short="A tela do iPhone, iPad ou Mac na sua TV. Código aberto, sem precisar de conta.",
    full="""Sem assinatura. Sem recursos pagos. Tudo é grátis, e sempre vai ser.

Não é grátis por enquanto. Não é grátis até o teste acabar. É grátis como o botão de ligar do controle remoto, e vai continuar assim.

O Mirrora transforma sua Android TV ou Google TV em um receptor compatível com o espelhamento de tela do AirPlay, o botão Espelhar Tela que já está na Central de Controle do seu iPhone, iPad e Mac.

Abra a Central de Controle. Toque em Espelhar Tela. Escolha sua TV. Esse é o tutorial inteiro.

A CONTA, DETALHADA
• Preço: 0, em qualquer moeda
• Assinatura: nenhuma
• Fim do teste grátis: nunca
• Versão "Pro": não existe
• Anúncios: nenhum, nem pequenininho
• Marcas d'água e limites de tempo: ausentes
• Conta, cadastro, e-mail: não precisa
• Total: continua 0

O QUE VOCÊ GANHA
• Sua tela inteira na TV: fotos, vídeos, apps, apresentações e jogos
• Fotos da viagem para o sofá inteiro, não só para quem está com o celular
• Música do iPhone nos alto-falantes da TV
• Vire o celular para tela cheia; na vertical, a tela fica bem centralizada
• Reprodução suave com o decodificador de vídeo por hardware da sua TV
• Sempre pronto: liga junto com a TV e espera em segundo plano
• Aparece quando você começa a espelhar e sai quando você para
• Privado por natureza: nada é gravado nem sai da sua rede de casa
• Dê um nome para a sua TV, do jeito que aparece na Central de Controle
• Se quiser, a TV pergunta antes de um novo dispositivo mostrar a tela
• Preencha a tela se preferir não ver barras pretas

POR QUE "GRÁTIS PARA SEMPRE" É MAIS QUE UMA PROMESSA
Promessas podem ser quebradas. Licenças, nem tanto. O Mirrora é código aberto sob a GNU GPL v3, e cada linha está pública em github.com/RanovaLabs/mirrora. Qualquer pessoa pode ler, compilar e compartilhar, e como ele usa outros softwares GPL, nunca pode virar um app fechado e pago. Aqui, grátis não é promoção de lançamento. Está na fundação.

BOM SABER
• O dispositivo Apple e a TV precisam estar na mesma rede Wi-Fi.
• Escolha "Permitir" quando o Mirrora pedir para sobrepor outros apps, assim o espelhamento aparece sozinho.
• Netflix, Apple TV+ e alguns outros serviços bloqueiam o espelhamento dos vídeos. É a proteção contra cópia deles, e nenhum app de espelhamento consegue mudar isso.

ACHOU UM BUG? CONTA PRA GENTE
O Mirrora é feito por um estúdio pequeno, e todo relato é lido. Se algo não funcionar na sua TV, mande um e-mail para ranovalabs@icloud.com ou abra uma issue em github.com/RanovaLabs/mirrora/issues. Diga o modelo da TV e o que a tela do Mirrora mostra, e a gente corrige.

Ajuda e dicas: ranovalabs.github.io/mirrora/support.html
""",
    notes="""• Corrigido: a música e o áudio do espelhamento podiam ficar mudos depois de alguns minutos
• Som melhor em Wi-Fi cheio: pacotes perdidos não causam mais estalos nem travadas
• Se o celular sair do Wi-Fi, a TV volta sozinha para a tela inicial
• Novas configurações: renomear a TV, perguntar antes de conectar, preencher a tela
• Agora em alemão, espanhol, francês, português (Brasil) e hindi""",
)

L["hi-IN"] = dict(
    title="Mirrora: टीवी पर स्क्रीन मिरर",
    short="iPhone, iPad या Mac की स्क्रीन टीवी पर दिखाएं। ओपन सोर्स, कोई अकाउंट नहीं।",
    full="""कोई सब्सक्रिप्शन नहीं। कोई पेड फ़ीचर नहीं। सब कुछ मुफ़्त है, और हमेशा रहेगा।

"अभी के लिए मुफ़्त" नहीं। "ट्रायल खत्म होने तक मुफ़्त" नहीं। रिमोट के ऑन बटन जितना मुफ़्त, और हमेशा ऐसा ही।

Mirrora आपके Android TV या Google TV को AirPlay स्क्रीन मिररिंग के साथ काम करने वाला रिसीवर बना देता है, यानी वही स्क्रीन मिररिंग बटन जो आपके iPhone, iPad और Mac के कंट्रोल सेंटर में पहले से है।

कंट्रोल सेंटर खोलें। स्क्रीन मिररिंग पर टैप करें। अपना टीवी चुनें। बस, इतना ही।

बिल, पूरा ब्योरा
• कीमत: 0, हर मुद्रा में
• सब्सक्रिप्शन: कोई नहीं
• फ़्री ट्रायल खत्म: कभी नहीं
• "Pro" वर्ज़न: है ही नहीं
• विज्ञापन: एक भी नहीं
• वॉटरमार्क और समय सीमा: नहीं
• अकाउंट, साइन-अप, ईमेल: ज़रूरत नहीं
• कुल: अब भी 0

बदले में आपको क्या मिलता है
• आपकी पूरी स्क्रीन टीवी पर: फ़ोटो, वीडियो, ऐप, स्लाइड और गेम
• छुट्टियों की फ़ोटो पूरे परिवार के लिए, सिर्फ़ फ़ोन पकड़े व्यक्ति के लिए नहीं
• iPhone का संगीत टीवी के स्पीकर पर
• पूरी स्क्रीन के लिए फ़ोन तिरछा करें; खड़ी स्क्रीन बीच में साफ़ दिखती है
• टीवी के अपने हार्डवेयर वीडियो डिकोडर से स्मूद प्लेबैक
• हमेशा तैयार: टीवी के साथ शुरू होता है और बैकग्राउंड में इंतज़ार करता है
• मिररिंग शुरू करते ही सामने आता है, बंद करते ही हट जाता है
• निजता का ध्यान: न कुछ रिकॉर्ड होता है, न आपके घर के नेटवर्क से बाहर जाता है
• अपने टीवी को नाम दें, जैसा कंट्रोल सेंटर में दिखे
• चाहें तो टीवी किसी नए डिवाइस की स्क्रीन दिखाने से पहले पूछेगा
• काली पट्टियां न चाहिए तो पूरी स्क्रीन भरें

"हमेशा मुफ़्त" सिर्फ़ वादा क्यों नहीं है
वादे टूट सकते हैं। लाइसेंस इतनी आसानी से नहीं। Mirrora, GNU GPL v3 के तहत ओपन सोर्स है, और इसकी हर लाइन github.com/RanovaLabs/mirrora पर सार्वजनिक है। कोई भी इसे पढ़ सकता है, बना सकता है और शेयर कर सकता है, और क्योंकि यह दूसरे GPL सॉफ़्टवेयर पर बना है, यह कभी बंद, पेड ऐप नहीं बन सकता। यहां मुफ़्त कोई लॉन्च ऑफ़र नहीं है। यह नींव में है।

जानने लायक बातें
• आपका Apple डिवाइस और टीवी एक ही वाई-फ़ाई पर होने चाहिए।
• जब Mirrora दूसरे ऐप के ऊपर दिखाने की अनुमति मांगे तो "अनुमति दें" चुनें, ताकि मिररिंग अपने-आप दिखे।
• Netflix, Apple TV+ और कुछ दूसरी सेवाएं अपने वीडियो की मिररिंग रोकती हैं। यह उनकी कॉपी सुरक्षा है, और कोई मिररिंग ऐप इसे नहीं बदल सकता।

कोई गड़बड़ी मिली? हमें बताएं
Mirrora एक छोटे स्टूडियो का ऐप है, और हर रिपोर्ट पढ़ी जाती है। अगर आपके टीवी पर कुछ काम न करे, तो ranovalabs@icloud.com पर ईमेल करें या github.com/RanovaLabs/mirrora/issues पर issue खोलें। अपने टीवी का मॉडल और Mirrora की स्क्रीन पर क्या लिखा है, बताएं, हम ठीक कर देंगे।

मदद और सुझाव: ranovalabs.github.io/mirrora/support.html
""",
    notes="""• ठीक किया: कुछ मिनट बाद संगीत और मिररिंग की आवाज़ बंद हो सकती थी
• भीड़ वाले वाई-फ़ाई पर बेहतर आवाज़: खोए पैकेट से अब चटक या रुकावट नहीं
• फ़ोन वाई-फ़ाई से हट जाए तो टीवी अपने-आप तैयार स्क्रीन पर लौट आता है
• नई सेटिंग: टीवी का नाम बदलें, नए डिवाइस से पहले पूछें, पूरी स्क्रीन भरें
• अब जर्मन, स्पैनिश, फ़्रेंच, पुर्तगाली (ब्राज़ील) और हिंदी में""",
)

for code in L:
    L[code]["full"] = L[code]["full"].rstrip() + "\n\n" + TM[code]

if __name__ == "__main__":
    import pathlib
    out = ["# Mirrora — translated Play listings (generated by translations.py)\n"]
    ok = True
    for code, d in L.items():
        for field, limit in (("title", 30), ("short", 80), ("full", 4000), ("notes", 500)):
            n = len(d[field])
            flag = "" if n <= limit else "  <-- TOO LONG"
            ok &= n <= limit
            print(f"{code:7} {field:6} {n:5}/{limit}{flag}")
        out.append(f"\n## {code}\n\n### App name\n{d['title']}\n\n### Short description\n{d['short']}\n\n"
                   f"### Full description\n{d['full']}\n\n### Release notes (1.1)\n{d['notes']}\n")
    pathlib.Path(__file__).with_name("listing-translations.md").write_text("".join(out))
    print("all within limits" if ok else "FIX LENGTHS")
