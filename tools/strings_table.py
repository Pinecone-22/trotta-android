import os
import xml.sax.saxutils as sx

RES = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "app", "src", "main", "res")

S = {
    "app_name": ("Trotta Bus (unofficial)", "Trotta Bus (non ufficiale)", "Trotta Bus (no oficial)",
                 "Trotta Bus (non officiel)", "Trotta Bus (inoffiziell)", "Trotta Bus (neoficial)"),
    "app_operator": ("Trotta Bus Services S.p.A.",) * 6,
    "disclaimer_short": (
        "Unofficial app, not affiliated with, endorsed by or connected to Trotta Bus Services S.p.A.",
        "App non ufficiale: non affiliata, approvata o collegata a Trotta Bus Services S.p.A.",
        "App no oficial: no está afiliada, aprobada ni vinculada a Trotta Bus Services S.p.A.",
        "Application non officielle : non affiliée, approuvée ou liée à Trotta Bus Services S.p.A.",
        "Inoffizielle App: nicht mit Trotta Bus Services S.p.A. verbunden und von ihr nicht gebilligt.",
        "Aplicație neoficială: nu este afiliată, aprobată sau legată de Trotta Bus Services S.p.A."),
    "about_title": ("About", "Informazioni", "Información", "À propos", "Über", "Despre"),
    "about_disclaimer_title": ("Not affiliated", "Nessuna affiliazione", "Sin afiliación",
                               "Aucune affiliation", "Keine Verbindung", "Fără afiliere"),
    "about_sources_title": ("Where the data comes from", "Da dove arrivano i dati", "De dónde vienen los datos",
                            "D'où viennent les données", "Woher die Daten kommen", "De unde vin datele"),
    "about_sources_body": (
        "Lines, stops and departure times are read from the official Trotta Bus pages and PDFs when they are "
        "loaded. Stop coordinates come from OpenStreetMap contributors (ODbL). "
        "Tickets are issued and validated by Trotta Bus Services S.p.A. on ticketonbus.trotta.it.",
        "Linee, fermate e orari di partenza vengono letti dalle pagine e dai PDF ufficiali Trotta Bus quando "
        "vengono caricati. Le coordinate delle fermate provengono da OpenStreetMap contributors (ODbL). "
        "I ticket sono emessi e validati da Trotta Bus Services S.p.A. "
        "su ticketonbus.trotta.it.",
        "Las líneas, paradas y horarios de salida se leen de las páginas y PDF oficiales de Trotta Bus al "
        "cargarlos. Las coordenadas de las paradas provienen de OpenStreetMap contributors (ODbL). "
        "Los billetes los emite y valida Trotta Bus Services S.p.A. en "
        "ticketonbus.trotta.it.",
        "Les lignes, arrêts et horaires de départ sont lus depuis les pages et PDF officiels Trotta Bus lors de "
        "leur chargement. Les coordonnées des arrêts proviennent d'OpenStreetMap contributors (ODbL). "
        "Les billets sont émis et validés par Trotta Bus Services S.p.A. sur "
        "ticketonbus.trotta.it.",
        "Linien, Haltestellen und Abfahrtszeiten werden beim Laden aus den offiziellen Trotta-Bus-Seiten und "
        "-PDFs gelesen. Haltestellenkoordinaten stammen von OpenStreetMap contributors (ODbL). "
        "Tickets werden von Trotta Bus Services S.p.A. auf ticketonbus.trotta.it "
        "ausgegeben und entwertet.",
        "Liniile, stațiile și orele de plecare sunt citite din paginile și PDF-urile oficiale Trotta Bus la "
        "încărcare. Coordonatele stațiilor provin de la OpenStreetMap contributors (ODbL). "
        "Biletele sunt emise și validate de Trotta Bus Services S.p.A. pe "
        "ticketonbus.trotta.it."),
    "about_trademark": (
        "Trotta Bus, Ticket on Bus and the operator's marks belong to their owners and are used here only to "
        "describe the service.",
        "Trotta Bus, Ticket on Bus e i marchi del gestore appartengono ai rispettivi titolari e sono usati qui "
        "solo per descrivere il servizio.",
        "Trotta Bus, Ticket on Bus y las marcas del operador pertenecen a sus titulares y se usan aquí solo para "
        "describir el servicio.",
        "Trotta Bus, Ticket on Bus et les marques de l'exploitant appartiennent à leurs titulaires et ne servent "
        "ici qu'à décrire le service.",
        "Trotta Bus, Ticket on Bus und die Marken des Betreibers gehören ihren Inhabern und dienen hier nur der "
        "Beschreibung des Angebots.",
        "Trotta Bus, Ticket on Bus și mărcile operatorului aparțin deținătorilor lor și sunt folosite aici doar "
        "pentru a descrie serviciul."),
    "about_version": ("Version %1$s", "Versione %1$s", "Versión %1$s", "Version %1$s", "Version %1$s", "Versiunea %1$s"),
    "language_title": ("Language", "Lingua", "Idioma", "Langue", "Sprache", "Limbă"),
    "language_system": ("System default", "Come il sistema", "Como el sistema", "Comme le système",
                        "Wie das System", "Ca sistemul"),

    "login_intro": ("Sign in to buy and validate your tickets.",
                    "Accedi per acquistare e validare i tuoi ticket.",
                    "Inicia sesión para comprar y validar tus billetes.",
                    "Connectez-vous pour acheter et valider vos billets.",
                    "Anmelden, um Tickets zu kaufen und zu entwerten.",
                    "Autentifică-te pentru a cumpăra și valida biletele."),
    "login_service": ("Service", "Servizio", "Servicio", "Service", "Betrieb", "Serviciu"),
    "field_email": ("E-mail",) * 6,
    "field_password": ("Password",) * 6,
    "action_show": ("Show", "Mostra", "Mostrar", "Afficher", "Anzeigen", "Arată"),
    "action_hide": ("Hide", "Nascondi", "Ocultar", "Masquer", "Verbergen", "Ascunde"),
    "action_sign_in": ("Sign in", "Accedi", "Iniciar sesión", "Se connecter", "Anmelden", "Autentificare"),
    "login_privacy": (
        "Credentials are sent only to ticketonbus.trotta.it. Your password is never stored unless you "
        "tick \"Remember password\"; then it is kept encrypted on this device only.",
        "Le credenziali vengono inviate solo a ticketonbus.trotta.it. La password non viene salvata, a meno "
        "che tu non spunti \"Ricorda la password\": in tal caso resta cifrata solo su questo dispositivo.",
        "Las credenciales se envían solo a ticketonbus.trotta.it. La contraseña no se guarda salvo que marques "
        "\"Recordar contraseña\"; entonces queda cifrada solo en este dispositivo.",
        "Les identifiants sont envoyés uniquement à ticketonbus.trotta.it. Le mot de passe n'est pas conservé "
        "sauf si vous cochez \"Mémoriser le mot de passe\" : il reste alors chiffré sur cet appareil seulement.",
        "Die Zugangsdaten gehen nur an ticketonbus.trotta.it. Das Passwort wird nicht gespeichert, außer Sie "
        "aktivieren \"Passwort merken\"; dann bleibt es verschlüsselt nur auf diesem Gerät.",
        "Datele de acces sunt trimise doar către ticketonbus.trotta.it. Parola nu este salvată decât dacă "
        "bifezi \"Ține minte parola\"; atunci rămâne criptată doar pe acest dispozitiv."),
    "transit_guest": ("Stops and lines (no sign-in)", "Fermate e linee (senza login)",
                      "Paradas y líneas (sin cuenta)", "Arrêts et lignes (sans compte)",
                      "Haltestellen und Linien (ohne Anmeldung)", "Stații și linii (fără cont)"),

    "home_title": ("Account", "Area riservata", "Cuenta", "Compte", "Konto", "Cont"),
    "home_greeting": ("Hi %1$s", "Ciao %1$s", "Hola %1$s", "Bonjour %1$s", "Hallo %1$s", "Salut %1$s"),
    "stat_active": ("Active", "Attivi", "Activos", "Actifs", "Aktiv", "Active"),
    "stat_to_validate": ("To validate", "Da validare", "Por validar", "À valider", "Zu entwerten", "De validat"),
    "stat_to_pay": ("To pay", "Da pagare", "Por pagar", "À payer", "Zu zahlen", "De plătit"),
    "tile_buy": ("Buy tickets", "Acquista ticket", "Comprar billetes", "Acheter des billets", "Tickets kaufen",
                 "Cumpără bilete"),
    "tile_buy_sub": ("Reserve and pay by card", "Prenota e paga con carta", "Reserva y paga con tarjeta",
                     "Réservez et payez par carte", "Reservieren und mit Karte zahlen", "Rezervă și plătește cu cardul"),
    "tile_wallet": ("Ticket wallet", "Borsellino ticket", "Cartera de billetes", "Portefeuille de billets",
                    "Ticket-Börse", "Portofel de bilete"),
    "tile_cart": ("Ticket cart", "Carrello ticket", "Carrito de billetes", "Panier de billets", "Ticket-Warenkorb",
                  "Coș de bilete"),
    "tile_cart_sub_empty": ("Nothing waiting for payment", "Nessun pagamento in sospeso", "Ningún pago pendiente",
                            "Aucun paiement en attente", "Keine offene Zahlung", "Nicio plată în așteptare"),
    "tile_history": ("Past tickets", "Storico ticket", "Billetes pasados", "Billets passés", "Frühere Tickets",
                     "Bilete anterioare"),
    "tile_transit": ("Stops and lines", "Fermate e linee", "Paradas y líneas", "Arrêts et lignes",
                     "Haltestellen und Linien", "Stații și linii"),
    "tile_transit_sub": ("Nearby stops and timetables", "Fermate vicine e orari", "Paradas cercanas y horarios",
                         "Arrêts proches et horaires", "Haltestellen in der Nähe und Fahrpläne",
                         "Stații apropiate și orare"),
    "section_running_ticket": ("Current ticket", "Ticket in corso", "Billete en curso", "Billet en cours",
                               "Laufendes Ticket", "Bilet în curs"),

    "buy_title": ("Buy tickets", "Acquista ticket", "Comprar billetes", "Acheter des billets", "Tickets kaufen",
                  "Cumpără bilete"),
    "buy_intro": (
        "Choose how many tickets to reserve. Payment is completed on the operator's secure Nexi page.",
        "Scegli quanti ticket vuoi prenotare. Il pagamento si completa sulla pagina sicura Nexi del gestore.",
        "Elige cuántos billetes reservar. El pago se completa en la página segura Nexi del operador.",
        "Choisissez le nombre de billets à réserver. Le paiement se fait sur la page Nexi sécurisée de l'exploitant.",
        "Wählen Sie die Anzahl der Tickets. Die Zahlung erfolgt auf der sicheren Nexi-Seite des Betreibers.",
        "Alege câte bilete rezervi. Plata se face pe pagina securizată Nexi a operatorului."),
    "action_book_pay": ("Reserve and pay", "Prenota e paga", "Reservar y pagar", "Réserver et payer",
                        "Reservieren und zahlen", "Rezervă și plătește"),
    "buy_note": (
        "Buy before boarding and validate within 1 minute of getting on. After paying you can validate it in the "
        "wallet.",
        "Il ticket va acquistato prima di salire sull'autobus e validato entro 1 minuto dalla salita. Dopo il "
        "pagamento potrai attivarlo dal Borsellino.",
        "Compra el billete antes de subir y valídalo en el plazo de 1 minuto. Tras el pago podrás activarlo en la "
        "cartera.",
        "Achetez avant de monter et validez dans la minute suivant la montée. Après paiement, activez-le dans le "
        "portefeuille.",
        "Vor dem Einsteigen kaufen und innerhalb von 1 Minute entwerten. Nach der Zahlung in der Ticket-Börse "
        "entwerten.",
        "Cumpără înainte de urcare și validează în 1 minut. După plată îl poți activa din portofel."),

    "wallet_title": ("Ticket wallet", "Borsellino ticket", "Cartera de billetes", "Portefeuille de billets",
                     "Ticket-Börse", "Portofel de bilete"),
    "wallet_empty": ("No tickets in the wallet yet.", "Non hai ticket nel borsellino.", "No hay billetes en la cartera.",
                     "Aucun billet dans le portefeuille.", "Noch keine Tickets in der Börse.",
                     "Nu ai bilete în portofel."),
    "action_validate_on_bus": ("Validate on the bus", "Valida sul bus", "Validar en el bus", "Valider dans le bus",
                               "Im Bus entwerten", "Validează în autobuz"),
    "action_qr": ("Ticket code / QR", "Codice / QR del ticket", "Código / QR del billete", "Code / QR du billet",
                  "Ticket-Code / QR", "Cod / QR bilet"),
    "dialog_validate_title": ("Validate the ticket", "Valida il ticket", "Validar el billete", "Valider le billet",
                              "Ticket entwerten", "Validează biletul"),
    "dialog_validate_body": (
        "Enter the vehicle code of the bus you are boarding and confirm within 1 minute of getting on.",
        "Inserisci il codice vettura del bus su cui stai salendo e conferma entro 1 minuto dalla salita.",
        "Introduce el código de vehículo del bus al que subes y confirma en el plazo de 1 minuto.",
        "Saisissez le code véhicule du bus que vous montez et confirmez dans la minute.",
        "Geben Sie den Fahrzeugcode des Busses ein und bestätigen Sie innerhalb von 1 Minute.",
        "Introdu codul vehiculului autobuzului în care urci și confirmă în 1 minut."),
    "field_vehicle_code": ("Vehicle code", "Codice vettura", "Código de vehículo", "Code véhicule",
                           "Fahrzeugcode", "Cod vehicul"),
    "dialog_validate_hint": (
        "The vehicle code is displayed on board; ask the driver if you cannot see it. A wrong code is refused by "
        "the system.",
        "Il codice vettura è esposto a bordo; se non lo vedi, chiedilo all'autista. Un codice errato viene "
        "rifiutato dal sistema.",
        "El código de vehículo se muestra a bordo; pídelo al conductor si no lo ves. Un código erróneo es "
        "rechazado por el sistema.",
        "Le code véhicule est affiché à bord ; demandez-le au conducteur sinon. Un code erroné est refusé par le "
        "système.",
        "Der Fahrzeugcode steht im Fahrzeug; fragen Sie sonst die Fahrerin oder den Fahrer. Ein falscher Code "
        "wird abgelehnt.",
        "Codul vehiculului este afișat la bord; cere-l șoferului dacă nu îl vezi. Un cod greșit este respins."),
    "action_validate": ("Validate", "Valida", "Validar", "Valider", "Entwerten", "Validează"),
    "action_cancel": ("Cancel", "Annulla", "Cancelar", "Annuler", "Abbrechen", "Anulează"),
    "label_booking": ("Reserved", "Prenotazione", "Reserva", "Réservation", "Reservierung", "Rezervare"),
    "label_purchase": ("Purchased", "Acquisto", "Compra", "Achat", "Kauf", "Achiziție"),
    "label_validity": ("Validity", "Validità", "Validez", "Validité", "Gültigkeit", "Valabilitate"),
    "label_valid_from": ("Valid from", "Valido dal", "Válido desde", "Valable du", "Gültig ab", "Valabil din"),
    "label_expires": ("Expires", "Scadenza", "Caduca", "Expire le", "Läuft ab", "Expiră"),
    "label_remaining": ("Time left", "Tempo rimasto", "Tiempo restante", "Temps restant", "Restzeit", "Timp rămas"),
    "label_price": ("Price", "Prezzo", "Precio", "Prix", "Preis", "Preț"),
    "label_transaction": ("Transaction", "Transazione", "Transacción", "Transaction", "Transaktion", "Tranzacție"),
    "label_payment_id": ("Payment id", "ID pagamento", "ID de pago", "ID de paiement", "Zahlungs-ID", "ID plată"),
    "validity_minutes": ("%1$d minutes", "%1$d minuti", "%1$d minutos", "%1$d minutes", "%1$d Minuten",
                         "%1$d minute"),
    "expired_label": ("expired", "scaduto", "caducado", "expiré", "abgelaufen", "expirat"),
    "status_not_active": ("Not active", "Non attivo", "No activo", "Non actif", "Nicht entwertet", "Neactiv"),
    "status_active": ("Active", "Attivo", "Activo", "Actif", "Entwertet", "Activ"),
    "status_expired": ("Expired", "Scaduto", "Caducado", "Expiré", "Abgelaufen", "Expirat"),
    "status_pending": ("Awaiting payment", "In attesa di pagamento", "Pendiente de pago", "En attente de paiement",
                       "Zahlung ausstehend", "În așteptarea plății"),
    "status_unknown": ("Unknown", "Sconosciuto", "Desconocido", "Inconnu", "Unbekannt", "Necunoscut"),
    "msg_ticket_validated": ("Ticket validated. Have a nice trip!", "Ticket validato. Buon viaggio!",
                             "Billete validado. ¡Buen viaje!", "Billet validé. Bon voyage !",
                             "Ticket entwertet. Gute Fahrt!", "Bilet validat. Călătorie plăcută!"),
    "msg_ticket_state": ("State updated: %1$s", "Stato aggiornato: %1$s", "Estado actualizado: %1$s",
                         "État mis à jour : %1$s", "Status aktualisiert: %1$s", "Stare actualizată: %1$s"),

    "history_title": ("Past tickets", "Storico ticket", "Billetes pasados", "Billets passés", "Frühere Tickets",
                      "Bilete anterioare"),
    "history_empty": ("No past tickets.", "Nessun ticket scaduto.", "No hay billetes pasados.",
                      "Aucun billet passé.", "Keine früheren Tickets.", "Nu există bilete anterioare."),
    "cart_title": ("Ticket cart", "Carrello ticket", "Carrito de billetes", "Panier de billets", "Ticket-Warenkorb",
                   "Coș de bilete"),
    "cart_empty": ("No reservation waiting for payment.", "Nessuna prenotazione in attesa di pagamento.",
                   "Ninguna reserva pendiente de pago.", "Aucune réservation en attente de paiement.",
                   "Keine Reservierung offen.", "Nicio rezervare în așteptare."),
    "cart_note": ("Until the payment goes through, the tickets cannot be validated.",
                  "Finché il pagamento non va a buon fine i ticket restano non attivabili.",
                  "Hasta que el pago se complete, los billetes no se pueden validar.",
                  "Tant que le paiement n'aboutit pas, les billets ne peuvent pas être validés.",
                  "Bis zur erfolgreichen Zahlung können die Tickets nicht entwertet werden.",
                  "Până la finalizarea plății, biletele nu pot fi validate."),
    "action_pay_nexi": ("Pay with Nexi", "Paga con Nexi", "Pagar con Nexi", "Payer avec Nexi", "Mit Nexi zahlen",
                        "Plătește cu Nexi"),
    "cart_pay_unavailable": ("Payment not available", "Pagamento non disponibile", "Pago no disponible",
                             "Paiement indisponible", "Zahlung nicht verfügbar", "Plată indisponibilă"),
    "cart_reserved_on": ("Reserved on %1$s", "Prenotato il %1$s", "Reservado el %1$s", "Réservé le %1$s",
                         "Reserviert am %1$s", "Rezervat la %1$s"),
    "cart_total": ("Total %1$s", "Totale %1$s", "Total %1$s", "Total %1$s", "Gesamt %1$s", "Total %1$s"),
    "cart_reservation": ("Reservation", "Prenotazione", "Reserva", "Réservation", "Reservierung", "Rezervare"),

    "transit_title": ("Stops and lines", "Fermate e linee", "Paradas y líneas", "Arrêts et lignes",
                      "Haltestellen und Linien", "Stații și linii"),
    "transit_nearby": ("Nearby stops", "Fermate vicine", "Paradas cercanas", "Arrêts proches",
                       "Haltestellen in der Nähe", "Stații apropiate"),
    "transit_locating": ("Finding your position…", "Ricerca della posizione…", "Buscando tu posición…",
                         "Recherche de votre position…", "Position wird gesucht…", "Se caută poziția…"),
    "transit_location_denied": (
        "Location permission denied. Enable it in the system settings to sort stops by distance.",
        "Permesso di localizzazione negato. Attivalo dalle impostazioni per ordinare le fermate per distanza.",
        "Permiso de ubicación denegado. Actívalo en los ajustes para ordenar las paradas por distancia.",
        "Autorisation de localisation refusée. Activez-la dans les réglages pour trier les arrêts par distance.",
        "Standort verweigert. Aktivieren Sie ihn in den Einstellungen, um Haltestellen nach Entfernung zu sortieren.",
        "Permisiune de locație refuzată. Activeaz-o din setări pentru a sorta stațiile după distanță."),
    "transit_location_prompt": (
        "Allow location to see the closest stops, walking distance and next buses.",
        "Consenti la posizione per vedere le fermate più vicine, la distanza a piedi e i prossimi bus.",
        "Permite la ubicación para ver las paradas más cercanas, la distancia a pie y los próximos autobuses.",
        "Autorisez la localisation pour voir les arrêts les plus proches, la distance à pied et les prochains bus.",
        "Standort erlauben, um nächste Haltestellen, Fußweg und nächste Busse zu sehen.",
        "Permite locația pentru a vedea stațiile apropiate, distanța pe jos și următoarele autobuze."),
    "action_use_location": ("Use my location", "Usa la mia posizione", "Usar mi ubicación", "Utiliser ma position",
                            "Meinen Standort verwenden", "Folosește locația mea"),
    "transit_nearby_empty": ("No stops in the dataset for this network.", "Nessuna fermata nel dataset per questa rete.",
                             "No hay paradas en los datos de esta red.", "Aucun arrêt dans les données de ce réseau.",
                             "Keine Haltestellen in diesem Netz.", "Nu există stații în datele acestei rețele."),
    "action_search_stops": ("Search stops", "Cerca fermate", "Buscar paradas", "Rechercher un arrêt",
                            "Haltestellen suchen", "Caută stații"),
    "action_lines_times": ("Lines and times", "Linee e orari", "Líneas y horarios", "Lignes et horaires",
                           "Linien und Zeiten", "Linii și ore"),
    "stops_title": ("Stops", "Fermate", "Paradas", "Arrêts", "Haltestellen", "Stații"),
    "stops_search_hint": ("Search by name or line (e.g. Focene)", "Cerca per nome o linea (es. Focene)",
                          "Busca por nombre o línea (p. ej. Focene)", "Rechercher par nom ou ligne (ex. Focene)",
                          "Nach Name oder Linie suchen (z. B. Focene)", "Caută după nume sau linie (ex. Focene)"),
    "stop_next": ("Next departures", "Prossimi passaggi", "Próximas salidas", "Prochains passages",
                  "Nächste Abfahrten", "Următoarele plecări"),
    "label_today": ("Today", "Oggi", "Hoy", "Aujourd'hui", "Heute", "Astăzi"),
    "label_tomorrow": ("Tomorrow", "Domani", "Mañana", "Demain", "Morgen", "Mâine"),
    "stops_none_scheduled": ("No service scheduled at this stop.", "Nessuna corsa in programma per questa fermata.",
                             "No hay servicio programado en esta parada.", "Aucun service prévu à cet arrêt.",
                             "Keine Fahrt an dieser Haltestelle geplant.", "Nicio cursă programată la această stație."),
    "transit_times_per_line": ("Times by line", "Orari per linea", "Horarios por línea", "Horaires par ligne",
                               "Zeiten je Linie", "Ore pe linie"),
    "transit_no_lines_for_stop": ("No line linked to this stop.", "Nessuna linea associata a questa fermata.",
                                  "Ninguna línea asociada a esta parada.", "Aucune ligne liée à cet arrêt.",
                                  "Keine Linie mit dieser Haltestelle verknüpft.", "Nicio linie asociată acestei stații."),
    "chip_approx": ("Approximate position", "Posizione approssimativa", "Posición aproximada",
                    "Position approximative", "Ungefähre Position", "Poziție aproximativă"),
    "lines_title": ("Lines and times", "Linee e orari", "Líneas y horarios", "Lignes et horaires",
                    "Linien und Zeiten", "Linii și ore"),
    "lines_filter_hint": ("Filter lines", "Filtra linea", "Filtrar líneas", "Filtrer les lignes",
                          "Linien filtern", "Filtrează liniile"),
    "lines_none": ("No line found.", "Nessuna linea trovata.", "No se encontró ninguna línea.",
                   "Aucune ligne trouvée.", "Keine Linie gefunden.", "Nicio linie găsită."),
    "line_from_to": ("From %1$s to %2$s", "Da %1$s a %2$s", "De %1$s a %2$s", "De %1$s à %2$s",
                     "Von %1$s nach %2$s", "De la %1$s la %2$s"),
    "line_summary": ("%1$d timetables · %2$d runs · %3$d stops", "%1$d tabelle · %2$d corse · %3$d fermate",
                     "%1$d tablas · %2$d servicios · %3$d paradas", "%1$d tableaux · %2$d courses · %3$d arrêts",
                     "%1$d Fahrpläne · %2$d Fahrten · %3$d Haltestellen",
                     "%1$d tabele · %2$d curse · %3$d stații"),
    "service_stops_times": ("Stops and times", "Fermate e orari", "Paradas y horarios", "Arrêts et horaires",
                            "Haltestellen und Zeiten", "Stații și ore"),
    "action_refresh": ("Refresh", "Aggiorna", "Actualizar", "Actualiser", "Aktualisieren", "Reîncarcă"),
    "action_back": ("Back", "Indietro", "Atrás", "Retour", "Zurück", "Înapoi"),
    "countdown_now": ("now", "ora", "ahora", "maintenant", "jetzt", "acum"),
    "countdown_minutes": ("in %1$d min", "tra %1$d min", "en %1$d min", "dans %1$d min", "in %1$d Min.",
                          "în %1$d min"),
    "countdown_hours": ("in %1$dh %2$dm", "tra %1$dh %2$dm", "en %1$dh %2$dm", "dans %1$dh %2$dm",
                        "in %1$dh %2$dm", "în %1$dh %2$dm"),
    "label_tomorrow_lower": ("tomorrow", "domani", "mañana", "demain", "morgen", "mâine"),
    "ticket_unknown": ("Ticket %1$s", "Ticket %1$s", "Billete %1$s", "Billet %1$s", "Ticket %1$s", "Bilet %1$s"),
    "transit_works_offline": (
        "The list of stops and lines is bundled and works without a connection; times come from the operator's "
        "published timetables.",
        "L'elenco di fermate e linee è incluso nell'app e funziona senza connessione; gli orari provengono dai "
        "tabulati pubblicati dal gestore.",
        "La lista de paradas y líneas está incluida y funciona sin conexión; los horarios provienen de los "
        "cuadros publicados por el operador.",
        "La liste des arrêts et lignes est intégrée et fonctionne hors ligne ; les horaires proviennent des "
        "tableaux publiés par l'exploitant.",
        "Die Liste der Haltestellen und Linien ist enthalten und funktioniert offline; Zeiten stammen aus den "
        "veröffentlichten Fahrplänen.",
        "Lista stațiilor și liniilor este inclusă și funcționează offline; orele provin din tabelele publicate."),
    "nav_home": ("Home", "Home", "Inicio", "Accueil", "Start", "Acasă"),
    "nav_transit": ("Stops", "Fermate", "Paradas", "Arrêts", "Haltestellen", "Stații"),
    "nav_tickets": ("Tickets", "Ticket", "Billetes", "Billets", "Tickets", "Bilete"),
    "nav_info": ("Info", "Info", "Info", "Infos", "Info", "Info"),
    "favourites_title": ("Favourite stops", "Fermate preferite", "Paradas favoritas", "Arrêts favoris",
                         "Favoriten", "Stații favorite"),
    "favourites_empty": ("No favourite stops yet. Open a stop and tap the star.",
                         "Nessuna fermata preferita. Apri una fermata e tocca la stella.",
                         "Aún no hay paradas favoritas. Abre una parada y toca la estrella.",
                         "Aucun arrêt favori. Ouvrez un arrêt et touchez l'étoile.",
                         "Noch keine Favoriten. Haltestelle öffnen und Stern antippen.",
                         "Nicio stație favorită. Deschide o stație și atinge steaua."),
    "favourite_add": ("Add to favourites", "Aggiungi ai preferiti", "Añadir a favoritos", "Ajouter aux favoris",
                      "Zu Favoriten hinzufügen", "Adaugă la favorite"),
    "favourite_remove": ("Remove from favourites", "Rimuovi dai preferiti", "Quitar de favoritos",
                         "Retirer des favoris", "Aus Favoriten entfernen", "Elimină din favorite"),
}

S.update({
    "msg_login_missing": ("Enter e-mail and password.", "Inserisci e-mail e password.",
                          "Introduce correo y contraseña.", "Saisissez e-mail et mot de passe.",
                          "E-Mail und Passwort eingeben.", "Introdu e-mailul și parola."),
    "msg_login_failed": ("Sign-in failed.", "Accesso non riuscito.", "No se pudo iniciar sesión.",
                         "Connexion impossible.", "Anmeldung fehlgeschlagen.", "Autentificare eșuată."),
    "msg_network_error": ("Something went wrong. Check your connection and try again.",
                          "Si è verificato un errore di rete. Controlla la connessione e riprova.",
                          "Se ha producido un error de red. Comprueba la conexión e inténtalo de nuevo.",
                          "Une erreur réseau est survenue. Vérifiez votre connexion et réessayez.",
                          "Netzwerkfehler. Verbindung prüfen und erneut versuchen.",
                          "Eroare de rețea. Verifică conexiunea și încearcă din nou."),
    "msg_logged_out": ("Signed out.", "Sessione chiusa.", "Sesión cerrada.", "Déconnecté.",
                       "Abgemeldet.", "Deconectat."),
    "msg_reservation_created": ("Reservation created: complete the payment to activate the tickets.",
                                "Prenotazione creata: completa il pagamento per attivare i ticket.",
                                "Reserva creada: completa el pago para activar los billetes.",
                                "Réservation créée : terminez le paiement pour activer les billets.",
                                "Reservierung erstellt: Zahlung abschließen, um die Tickets zu aktivieren.",
                                "Rezervare creată: finalizează plata pentru a activa biletele."),
    "msg_reservation_failed": ("Reservation failed.", "Prenotazione non riuscita.", "No se pudo reservar.",
                               "Réservation impossible.", "Reservierung fehlgeschlagen.", "Rezervare eșuată."),
    "msg_location_unavailable": ("Position not available. Check that GPS is on.",
                                 "Posizione non disponibile. Controlla il GPS.",
                                 "Ubicación no disponible. Comprueba el GPS.",
                                 "Position indisponible. Vérifiez le GPS.",
                                 "Position nicht verfügbar. GPS prüfen.",
                                 "Poziție indisponibilă. Verifică GPS-ul."),
    "msg_dataset_error": ("Could not read the transit data.", "Impossibile leggere i dati di transito.",
                          "No se pudieron leer los datos de tránsito.", "Impossible de lire les données de transport.",
                          "Verkehrsdaten konnten nicht gelesen werden.", "Datele de transport nu au putut fi citite."),
    "msg_activation_unconfirmed": ("Activation not confirmed by the server. Try again.",
                                   "Attivazione non confermata dal server. Riprova.",
                                   "El servidor no confirmó la activación. Inténtalo de nuevo.",
                                   "Activation non confirmée par le serveur. Réessayez.",
                                   "Aktivierung vom Server nicht bestätigt. Erneut versuchen.",
                                   "Activare neconfirmată de server. Încearcă din nou."),
    "msg_ticket_not_activatable": ("This ticket cannot be validated.", "Ticket non attivabile.",
                                  "Este billete no se puede validar.", "Ce billet ne peut pas être validé.",
                                  "Dieses Ticket kann nicht entwertet werden.", "Acest bilet nu poate fi validat."),
    "msg_vehicle_code_invalid": ("Enter the vehicle code: digits only, 1 to 4.",
                                 "Inserisci il codice vettura: solo cifre, da 1 a 4.",
                                 "Introduce el código de vehículo: solo dígitos, de 1 a 4.",
                                 "Saisissez le code véhicule : chiffres uniquement, de 1 à 4.",
                                 "Fahrzeugcode eingeben: nur Ziffern, 1 bis 4.",
                                 "Introdu codul vehiculului: doar cifre, de la 1 la 4."),
    "msg_ticket_expired": ("Ticket expired.", "Ticket scaduto.", "Billete caducado.", "Billet expiré.",
                           "Ticket abgelaufen.", "Bilet expirat."),
    "msg_nothing_to_pay": ("Nothing to pay.", "Nessun pagamento in sospeso.", "Nada que pagar.",
                           "Rien à payer.", "Keine Zahlung offen.", "Nimic de plătit."),
    "msg_fetch_failed": ("Could not update the data.", "Impossibile aggiornare i dati.",
                         "No se pudieron actualizar los datos.", "Impossible de mettre à jour les données.",
                         "Daten konnten nicht aktualisiert werden.", "Datele nu au putut fi actualizate."),
})

S.update({
    "tenant_fiumicino": ("TPL Fiumicino",) * 6,
    "tenant_campobasso": ("TPL Campobasso",) * 6,
    "day_feriale": ("Weekdays", "Feriali", "Laborables", "Jours ouvrables", "Werktags", "Zile lucrătoare"),
    "day_sabato": ("Saturdays", "Sabato", "Sábados", "Samedis", "Samstags", "Sâmbăta"),
    "day_festivo": ("Sundays and holidays", "Festivi", "Domingos y festivos", "Dimanches et fêtes",
                    "Sonntage und Feiertage", "Duminici și sărbători"),
    "day_scolastico": ("School days", "Scolastico", "Días lectivos", "Jours scolaires", "Schultage",
                       "Zile școlare"),
    "season_annual": ("All year", "Tutto l'anno", "Todo el año", "Toute l'année", "Ganzjährig",
                      "Tot anul"),
    "season_winter": ("Winter", "Invernale", "Invierno", "Hiver", "Winter", "Iarnă"),
    "season_summer": ("Summer", "Estiva", "Verano", "Été", "Sommer", "Vară"),
})

S.update({
    "action_sign_out": ("Sign out", "Esci", "Salir", "Se déconnecter", "Abmelden", "Deconectare"),
    "action_nearby": ("Nearby", "Vicine", "Cercanas", "Proches", "In der Nähe", "Apropiate"),
})

S.update({
})

S.update({
})

S.update({
    "line_label": ("Line %1$s", "Linea %1$s", "Línea %1$s", "Ligne %1$s", "Linie %1$s", "Linia %1$s"),
    "stop_code_label": ("Code %1$s", "Cod. %1$s", "Cód. %1$s", "Code %1$s", "Code %1$s", "Cod %1$s"),
    "dialog_sign_out_title": ("Sign out?", "Uscire?", "¿Cerrar sesión?", "Se déconnecter ?", "Abmelden?",
                              "Te deconectezi?"),
    "dialog_sign_out_body": (
        "You will need to sign in again to see your tickets.",
        "Dovrai accedere di nuovo per vedere i tuoi ticket.",
        "Tendrás que iniciar sesión de nuevo para ver tus billetes.",
        "Vous devrez vous reconnecter pour voir vos billets.",
        "Zum Anzeigen der Tickets ist eine erneute Anmeldung nötig.",
        "Va trebui să te autentifici din nou pentru a-ți vedea biletele."),
    "source_credit": ("Official timetables – www.trotta.it", "Orari ufficiali – www.trotta.it",
                      "Horarios oficiales – www.trotta.it", "Horaires officiels – www.trotta.it",
                      "Offizielle Fahrpläne – www.trotta.it", "Orare oficiale – www.trotta.it"),
    "login_remember_password": ("Remember password", "Ricorda la password", "Recordar contraseña",
                                "Mémoriser le mot de passe", "Passwort merken", "Ține minte parola"),
})

S.update({
    "login_create_account": ("Create an account", "Crea un account", "Crear una cuenta", "Créer un compte",
                             "Konto erstellen", "Creează un cont"),
    "login_forgot_password": ("Forgot your password?", "Password dimenticata?", "¿Olvidaste tu contraseña?",
                              "Mot de passe oublié ?", "Passwort vergessen?", "Ai uitat parola?"),
    "register_title": ("Create an account", "Crea un account", "Crear una cuenta", "Créer un compte",
                       "Konto erstellen", "Creează un cont"),
    "register_intro": (
        "Create your Ticket on Bus account to buy and validate tickets. The account is created on the "
        "operator's site, ticketonbus.trotta.it, not by this app.",
        "Crea il tuo account Ticket on Bus per acquistare e validare i biglietti. L'account viene creato sul "
        "sito del gestore, ticketonbus.trotta.it, non da questa app.",
        "Crea tu cuenta de Ticket on Bus para comprar y validar billetes. La cuenta se crea en el sitio del "
        "operador, ticketonbus.trotta.it, no en esta app.",
        "Créez votre compte Ticket on Bus pour acheter et valider vos billets. Le compte est créé sur le site "
        "de l'exploitant, ticketonbus.trotta.it, pas par cette application.",
        "Erstelle dein Ticket-on-Bus-Konto, um Tickets zu kaufen und zu entwerten. Das Konto wird auf der "
        "Website des Betreibers, ticketonbus.trotta.it, angelegt, nicht von dieser App.",
        "Creează-ți contul Ticket on Bus pentru a cumpăra și valida bilete. Contul se creează pe site-ul "
        "operatorului, ticketonbus.trotta.it, nu prin această aplicație."),
    "field_first_name": ("First name", "Nome", "Nombre", "Prénom", "Vorname", "Prenume"),
    "field_last_name": ("Last name", "Cognome", "Apellidos", "Nom", "Nachname", "Nume"),
    "field_password_confirm": ("Confirm password", "Conferma password", "Confirmar contraseña",
                               "Confirmer le mot de passe", "Passwort bestätigen", "Confirmă parola"),
    "action_register": ("Create account", "Crea account", "Crear cuenta", "Créer le compte",
                        "Konto erstellen", "Creează contul"),
    "password_rules": (
        "At least 8 characters, with a capital letter, a lowercase letter and a number.",
        "Almeno 8 caratteri, con una maiuscola, una minuscola e un numero.",
        "Al menos 8 caracteres, con una mayúscula, una minúscula y un número.",
        "Au moins 8 caractères, avec une majuscule, une minuscule et un chiffre.",
        "Mindestens 8 Zeichen mit einem Großbuchstaben, einem Kleinbuchstaben und einer Zahl.",
        "Cel puțin 8 caractere, cu o literă mare, o literă mică și o cifră."),
    "error_field_required": ("Required.", "Campo obbligatorio.", "Obligatorio.", "Obligatoire.",
                             "Pflichtfeld.", "Câmp obligatoriu."),
    "error_email_invalid": ("Enter a valid e-mail address.", "Inserisci un indirizzo e-mail valido.",
                            "Introduce un correo electrónico válido.", "Saisissez une adresse e-mail valide.",
                            "Gib eine gültige E-Mail-Adresse ein.", "Introdu o adresă de e-mail validă."),
    "error_password_invalid": ("The password does not meet the requirements.",
                               "La password non rispetta i requisiti.",
                               "La contraseña no cumple los requisitos.",
                               "Le mot de passe ne respecte pas les exigences.",
                               "Das Passwort erfüllt die Anforderungen nicht.",
                               "Parola nu respectă cerințele."),
    "error_password_mismatch": ("The passwords do not match.", "Le password non coincidono.",
                                "Las contraseñas no coinciden.", "Les mots de passe ne correspondent pas.",
                                "Die Passwörter stimmen nicht überein.", "Parolele nu coincid."),
    "register_privacy_note": (
        "By creating an account you accept the operator's privacy notice. Your data goes to Trotta Bus "
        "Services S.p.A., not to the app's developer.",
        "Creando l'account accetti l'informativa privacy del gestore. I tuoi dati vanno a Trotta Bus Services "
        "S.p.A., non allo sviluppatore dell'app.",
        "Al crear la cuenta aceptas la política de privacidad del operador. Tus datos van a Trotta Bus "
        "Services S.p.A., no al desarrollador de la app.",
        "En créant le compte, vous acceptez la politique de confidentialité de l'exploitant. Vos données vont "
        "à Trotta Bus Services S.p.A., pas au développeur de l'application.",
        "Mit der Kontoerstellung akzeptierst du die Datenschutzerklärung des Betreibers. Deine Daten gehen an "
        "Trotta Bus Services S.p.A., nicht an den Entwickler der App.",
        "Creând contul accepți politica de confidențialitate a operatorului. Datele tale merg la Trotta Bus "
        "Services S.p.A., nu la dezvoltatorul aplicației."),
    "action_read_privacy": ("Read the privacy notice", "Leggi l'informativa privacy",
                            "Leer la política de privacidad", "Lire la politique de confidentialité",
                            "Datenschutzerklärung lesen", "Citește politica de confidențialitate"),
    "msg_register_sent": (
        "Registration sent. If the site asks you to confirm by e-mail, do it, then sign in.",
        "Registrazione inviata. Se il sito chiede di confermare via e-mail, fallo e poi accedi.",
        "Registro enviado. Si el sitio pide confirmarlo por correo, hazlo y luego inicia sesión.",
        "Inscription envoyée. Si le site demande une confirmation par e-mail, faites-la, puis connectez-vous.",
        "Registrierung gesendet. Verlangt die Website eine Bestätigung per E-Mail, bestätige sie und melde "
        "dich dann an.",
        "Înregistrare trimisă. Dacă site-ul cere confirmarea prin e-mail, fă-o, apoi autentifică-te."),
    "msg_register_failed": (
        "The site did not accept the registration. Check that the e-mail is not already registered and that "
        "the password meets the requirements.",
        "Il sito non ha accettato la registrazione. Controlla che l'e-mail non sia già registrata e che la "
        "password rispetti i requisiti.",
        "El sitio no aceptó el registro. Comprueba que el correo no esté ya registrado y que la contraseña "
        "cumpla los requisitos.",
        "Le site n'a pas accepté l'inscription. Vérifiez que l'e-mail n'est pas déjà utilisé et que le mot de "
        "passe respecte les exigences.",
        "Die Website hat die Registrierung nicht akzeptiert. Prüfe, ob die E-Mail schon registriert ist und "
        "das Passwort die Anforderungen erfüllt.",
        "Site-ul nu a acceptat înregistrarea. Verifică dacă e-mailul nu este deja folosit și dacă parola "
        "respectă cerințele."),
    "reset_title": ("Reset password", "Reimposta la password", "Restablecer la contraseña",
                    "Réinitialiser le mot de passe", "Passwort zurücksetzen", "Resetează parola"),
    "reset_intro": (
        "Enter the e-mail you registered with. The site will send you a link to choose a new password.",
        "Inserisci l'e-mail con cui ti sei registrato. Il sito ti invierà un collegamento per scegliere una "
        "nuova password.",
        "Introduce el correo con el que te registraste. El sitio te enviará un enlace para elegir una nueva "
        "contraseña.",
        "Saisissez l'e-mail avec lequel vous vous êtes inscrit. Le site vous enverra un lien pour choisir un "
        "nouveau mot de passe.",
        "Gib die E-Mail-Adresse ein, mit der du dich registriert hast. Die Website sendet dir einen Link zum "
        "Festlegen eines neuen Passworts.",
        "Introdu e-mailul cu care te-ai înregistrat. Site-ul îți va trimite un link pentru a alege o parolă "
        "nouă."),
    "action_send_reset_link": ("Send the link", "Invia il collegamento", "Enviar el enlace", "Envoyer le lien",
                               "Link senden", "Trimite linkul"),
    "msg_reset_sent": (
        "If the address is registered, you will receive an e-mail with the link to choose a new password.",
        "Se l'indirizzo è registrato, riceverai un'e-mail con il collegamento per scegliere una nuova "
        "password.",
        "Si la dirección está registrada, recibirás un correo con el enlace para elegir una nueva contraseña.",
        "Si l'adresse est enregistrée, vous recevrez un e-mail avec le lien pour choisir un nouveau mot de "
        "passe.",
        "Ist die Adresse registriert, erhältst du eine E-Mail mit dem Link zum Festlegen eines neuen "
        "Passworts.",
        "Dacă adresa este înregistrată, vei primi un e-mail cu linkul pentru a alege o parolă nouă."),
    "msg_reset_failed": (
        "The site did not accept the request. Check the e-mail address and try again.",
        "Il sito non ha accettato la richiesta. Controlla l'indirizzo e-mail e riprova.",
        "El sitio no aceptó la solicitud. Comprueba el correo e inténtalo de nuevo.",
        "Le site n'a pas accepté la demande. Vérifiez l'adresse e-mail et réessayez.",
        "Die Website hat die Anfrage nicht akzeptiert. Prüfe die E-Mail-Adresse und versuche es erneut.",
        "Site-ul nu a acceptat cererea. Verifică adresa de e-mail și încearcă din nou."),
})

S.update({
    "tile_account": ("My account", "Il mio account", "Mi cuenta", "Mon compte", "Mein Konto", "Contul meu"),
    "tile_account_sub": ("Your details and password", "I tuoi dati e la password", "Tus datos y la contraseña",
                         "Vos données et le mot de passe", "Deine Daten und das Passwort",
                         "Datele și parola ta"),
    "account_title": ("My account", "Il mio account", "Mi cuenta", "Mon compte", "Mein Konto", "Contul meu"),
    "account_name": ("Name", "Nome", "Nombre", "Nom", "Name", "Nume"),
    "account_email": ("E-mail", "E-mail", "Correo electrónico", "E-mail", "E-Mail", "E-mail"),
    "account_service": ("Service", "Servizio", "Servicio", "Service", "Dienst", "Serviciu"),
    "account_password_title": ("Password", "Password", "Contraseña", "Mot de passe", "Passwort", "Parolă"),
    "account_change_password": ("Change password", "Cambia password", "Cambiar contraseña",
                                "Changer le mot de passe", "Passwort ändern", "Schimbă parola"),
    "account_change_password_body": (
        "The site does not allow changing it from the app. We ask it to e-mail a link for choosing a new one "
        "to the address of your account.",
        "Il sito non permette di cambiarla dall'app. Chiediamo che ti invii un collegamento per sceglierne "
        "una nuova all'indirizzo del tuo account.",
        "El sitio no permite cambiarla desde la app. Pedimos que envíe un enlace para elegir una nueva a la "
        "dirección de tu cuenta.",
        "Le site ne permet pas de le changer depuis l'application. Nous demandons l'envoi d'un lien pour en "
        "choisir un nouveau à l'adresse de votre compte.",
        "Die Website erlaubt das nicht aus der App. Wir lassen dir einen Link zum Festlegen eines neuen "
        "Passworts an die Adresse deines Kontos senden.",
        "Site-ul nu permite schimbarea ei din aplicație. Cerem să îți trimită un link pentru a alege una "
        "nouă la adresa contului tău."),
    "account_saved_password": (
        "A password is saved, encrypted, on this device.",
        "Una password è salvata, cifrata, su questo dispositivo.",
        "Hay una contraseña guardada, cifrada, en este dispositivo.",
        "Un mot de passe est enregistré, chiffré, sur cet appareil.",
        "Auf diesem Gerät ist ein Passwort verschlüsselt gespeichert.",
        "O parolă este salvată, criptată, pe acest dispozitiv."),
    "account_forget_password": ("Forget the saved password", "Dimentica la password salvata",
                                "Olvidar la contraseña guardada", "Oublier le mot de passe enregistré",
                                "Gespeichertes Passwort vergessen", "Uită parola salvată"),
    "msg_password_forgotten": ("Saved password removed.", "Password salvata rimossa.",
                               "Contraseña guardada eliminada.", "Mot de passe enregistré supprimé.",
                               "Gespeichertes Passwort entfernt.", "Parola salvată a fost ștearsă."),
    "account_data_title": ("Your data", "I tuoi dati", "Tus datos", "Vos données", "Deine Daten",
                           "Datele tale"),
    "account_data_body": (
        "The operator's site has no way to correct or delete an account. To change your name or delete the "
        "account, write to Trotta Bus Services: we prepare the message for you.",
        "Il sito del gestore non permette di correggere o cancellare un account. Per cambiare il nome o "
        "cancellarlo scrivi a Trotta Bus Services: ti prepariamo noi il messaggio.",
        "El sitio del operador no permite corregir ni eliminar una cuenta. Para cambiar el nombre o "
        "eliminarla, escribe a Trotta Bus Services: te preparamos el mensaje.",
        "Le site de l'exploitant ne permet pas de corriger ni de supprimer un compte. Pour changer le nom ou "
        "le supprimer, écrivez à Trotta Bus Services : nous préparons le message.",
        "Die Website des Betreibers bietet keine Möglichkeit, ein Konto zu korrigieren oder zu löschen. Um "
        "den Namen zu ändern oder das Konto zu löschen, schreibe an Trotta Bus Services: wir bereiten die "
        "Nachricht für dich vor.",
        "Site-ul operatorului nu permite corectarea sau ștergerea unui cont. Pentru a schimba numele sau a-l "
        "șterge, scrie la Trotta Bus Services: îți pregătim noi mesajul."),
    "account_write_to_operator": ("Write to Trotta", "Scrivi a Trotta", "Escribir a Trotta",
                                  "Écrire à Trotta", "An Trotta schreiben", "Scrie la Trotta"),
})

P = {
    "n_tickets": (
        ("%1$d ticket", "%1$d tickets"), ("%1$d ticket", "%1$d ticket"), ("%1$d billete", "%1$d billetes"),
        ("%1$d billet", "%1$d billets"), ("%1$d Ticket", "%1$d Tickets"),
        ("%1$d bilet", "%1$d bilete", "%1$d bilete")),
    "n_stops": (
        ("%1$d stop", "%1$d stops"), ("%1$d fermata", "%1$d fermate"), ("%1$d parada", "%1$d paradas"),
        ("%1$d arrêt", "%1$d arrêts"), ("%1$d Haltestelle", "%1$d Haltestellen"),
        ("%1$d stație", "%1$d stații", "%1$d stații")),
    "n_runs": (
        ("%1$d run", "%1$d runs"), ("%1$d corsa", "%1$d corse"), ("%1$d servicio", "%1$d servicios"),
        ("%1$d course", "%1$d courses"), ("%1$d Fahrt", "%1$d Fahrten"),
        ("%1$d cursă", "%1$d curse", "%1$d curse")),
    "walk_minutes": (
        ("%1$d min on foot", "%1$d min on foot"), ("%1$d min a piedi", "%1$d min a piedi"),
        ("%1$d min a pie", "%1$d min a pie"), ("%1$d min à pied", "%1$d min à pied"),
        ("%1$d Min. zu Fuß", "%1$d Min. zu Fuß"), ("%1$d min pe jos", "%1$d min pe jos", "%1$d min pe jos")),
}

LANGS = ["", "-it", "-es", "-fr", "-de", "-ro"]
MANY_LANGS = {"-it", "-es", "-fr"}

def esc(text):
    # Android drops unescaped double quotes from string resources, so escape both kinds
    text = text.replace("'", "\\'").replace('"', '\\"')
    return sx.escape(text)

def main():
    for idx, suffix in enumerate(LANGS):
        folder = os.path.join(RES, "values" + suffix)
        os.makedirs(folder, exist_ok=True)
        lines = ['<?xml version="1.0" encoding="utf-8"?>',
                 "<resources>"]
        for key, values in S.items():
            lines.append(f'    <string name="{key}">{esc(values[idx])}</string>')
        for key, values in P.items():
            forms = values[idx]
            lines.append(f'    <plurals name="{key}">')
            lines.append(f'        <item quantity="one">{esc(forms[0])}</item>')
            if len(forms) == 3:
                lines.append(f'        <item quantity="few">{esc(forms[1])}</item>')
                lines.append(f'        <item quantity="other">{esc(forms[2])}</item>')
            else:
                if suffix in MANY_LANGS:
                    # these languages require "many" (for large round numbers) as well
                    lines.append(f'        <item quantity="many">{esc(forms[1])}</item>')
                lines.append(f'        <item quantity="other">{esc(forms[1])}</item>')
            lines.append("    </plurals>")
        lines.append("</resources>")
        with open(os.path.join(folder, "strings.xml"), "w", encoding="utf-8") as fh:
            fh.write("\n".join(lines) + "\n")
        print(f"values{suffix or ' (default)'}: {len(S)} strings, {len(P)} plurals")

if __name__ == "__main__":
    main()
