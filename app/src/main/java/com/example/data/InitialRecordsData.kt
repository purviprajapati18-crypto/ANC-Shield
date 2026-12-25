package com.gp.ancshield.data

import com.gp.ancshield.domain.TechoFormulas

object InitialRecordsData {

    const val DEFAULT_GOOGLE_SHEET_ID = "1GsiKOA5e7Sj1Z7OjubMhxXvL0oKNI1m8Rla1Mz3Z0UM"
    const val DEFAULT_GOOGLE_SHEET_URL =
        "https://docs.google.com/spreadsheets/d/1GsiKOA5e7Sj1Z7OjubMhxXvL0oKNI1m8Rla1Mz3Z0UM/edit?usp=drivesdk"

    // Exact 55-record ANC Shield Morjadi Google Sheet CSV (Sub-Centre Morjadi, PHC sagai)
    val RAW_ANC_SHIELD_MORJADI_CSV: String = """
,,,,,,,,,,,,,,,,,Visit Time / Missed / Done,,,,આ તારીખ તમે ટેકો માં નાખેલી છે. Not Done વાળી એન્ટ્રી બાકી છે.,,,,આ બંને તારીખ વચ્ચે એન્ટ્રી કરવી.,,આ બંને તારીખ વચ્ચે એન્ટ્રી કરવી.,,આ બંને તારીખ વચ્ચે એન્ટ્રી કરવી.,,આ બંને તારીખ વચ્ચે એન્ટ્રી કરવી.,,Namoshree Form Approved,Age
ID,Name,PHC,SC,LMP,EDD,Mobile,Husband Mobile,Moderate Hb(7 to 9.9 gm%),Severe Hb(<7 gm%),TD1,TD2/B,BgRh Test Done,Rh-ve,HbsAg Test Done,HIV Test Done,Sickle Test Done,ANC 1,ANC 2,ANC 3,ANC 4,ANC 1,ANC 2,ANC 3,ANC 4,ANC 1,ANC 1,ANC 2,ANC 2,ANC 3,ANC 3,ANC 4,ANC 4,,
A123070203N,લક્ષ્મીબેન કમલેશભાઈ વસાવા,sagai,Morjadi,29-Jan-2026,6-Nov-2026,8140754236,,,,19-Jun-2026,17-Jul-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,14-Apr-2026,21-May-2026,31-Jul-2026,25-Sep-2026,2-Mar-2026,23-Apr-2026,24-Apr-2026,14-Jul-2026,31-Jul-2026,23-Sep-2026,25-Sep-2026,6-Nov-2026,No,26
A129229059N,રેખા દિનેશ વસાવા,sagai,Morjadi,11-Feb-2026,19-Nov-2026,9165151651,,,,Not Given,8-Apr-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,8-Apr-2026,20-May-2026,13-Aug-2026,8-Oct-2026,15-Mar-2026,6-May-2026,7-May-2026,27-Jul-2026,13-Aug-2026,6-Oct-2026,8-Oct-2026,19-Nov-2026,Yes,23
A145478698N,મિત્તલબેન અંબાલાલભાઈ વસાવા,sagai,Morjadi,15-Feb-2026,23-Nov-2026,8849728461,,,,23-Oct-2026,Not Given,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,1-May-2026,21-May-2026,11-Sep-2026,14-Oct-2026,19-Mar-2026,10-May-2026,11-May-2026,31-Jul-2026,17-Aug-2026,10-Oct-2026,12-Oct-2026,23-Nov-2026,No,26
A115917994N,રક્ષાબેન સોનુભાઈ વસાવા,sagai,Morjadi,15-Feb-2026,23-Nov-2026,9023516470,,,,Not Given,22-Apr-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,21-Apr-2026,21-May-2026,11-Sep-2026,14-Oct-2026,19-Mar-2026,10-May-2026,11-May-2026,31-Jul-2026,17-Aug-2026,10-Oct-2026,12-Oct-2026,23-Nov-2026,No,27
A131122635N,શર્મિલા રાકેશ વસાવા,sagai,Morjadi,19-Feb-2026,27-Nov-2026,9978638740,9586661766,,,Not Given,13-Nov-2026,No,,No,No,No,Missed,,,Visit Time,13-Nov-2026,Not Done,Not Done,Not Done,23-Mar-2026,14-May-2026,15-May-2026,4-Aug-2026,21-Aug-2026,14-Oct-2026,16-Oct-2026,27-Nov-2026,No,25
A132082832N,સુનિતા કલ્પેશ વસાવા,sagai,Morjadi,19-Feb-2026,27-Nov-2026,9198686866,,,,Not Given,22-Apr-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,17-Apr-2026,19-May-2026,11-Sep-2026,16-Oct-2026,23-Mar-2026,14-May-2026,15-May-2026,4-Aug-2026,21-Aug-2026,14-Oct-2026,16-Oct-2026,27-Nov-2026,Yes,22
A067585938,કરીશમા વણકર વસાવા,sagai,Morjadi,20-Feb-2026,28-Nov-2026,9328052462,,,,15-Apr-2026,20-May-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,13-Apr-2026,19-May-2026,11-Sep-2026,17-Oct-2026,24-Mar-2026,15-May-2026,16-May-2026,5-Aug-2026,22-Aug-2026,15-Oct-2026,17-Oct-2026,28-Nov-2026,No,33
A83199211N,વહિતાબેન નરપતભાઇ વસાવા,sagai,Morjadi,8-Mar-2026,14-Dec-2026,9913280642,,,,Not Given,3-Jun-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,22-May-2026,3-Jun-2026,7-Sep-2026,2-Nov-2026,9-Apr-2026,31-May-2026,1-Jun-2026,21-Aug-2026,7-Sep-2026,31-Oct-2026,2-Nov-2026,14-Dec-2026,No,31
A114051944N,આરતી pravin vasava,sagai,Morjadi,11-Mar-2026,17-Dec-2026,8952869526,,,,Not Given,27-May-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,22-May-2026,5-Jun-2026,10-Sep-2026,5-Nov-2026,12-Apr-2026,3-Jun-2026,4-Jun-2026,24-Aug-2026,10-Sep-2026,3-Nov-2026,5-Nov-2026,17-Dec-2026,No,23
A110924091N,લતાબેન અનિલભાઈ વસાવા,sagai,Morjadi,14-Mar-2026,20-Dec-2026,9106372642,,Yes,,Not Given,3-Jun-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,19-May-2026,8-Jun-2026,13-Sep-2026,13-Nov-2026,15-Apr-2026,6-Jun-2026,7-Jun-2026,27-Aug-2026,13-Sep-2026,6-Nov-2026,8-Nov-2026,20-Dec-2026,No,27
A130614234N,સુકાબેન નિલેશભાઈ વસાવા,sagai,Morjadi,17-Mar-2026,23-Dec-2026,7874028467,,,,Not Given,23-Oct-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Done,11-May-2026,15-Jun-2026,16-Sep-2026,12-Nov-2026,18-Apr-2026,9-Jun-2026,10-Jun-2026,30-Aug-2026,16-Sep-2026,9-Nov-2026,11-Nov-2026,23-Dec-2026,No,23
A145876506N,ચંદના સુનિલભાઈ વસાવા,sagai,Morjadi,21-Mar-2026,27-Dec-2026,6354935882,,Yes,,3-Jun-2026,1-Jul-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Visit Time,1-Jun-2026,15-Jun-2026,20-Sep-2026,Not Done,22-Apr-2026,13-Jun-2026,14-Jun-2026,3-Sep-2026,20-Sep-2026,13-Nov-2026,15-Nov-2026,27-Dec-2026,Yes,19
A123070036N,સંજનાબેન નારસીંગભાઈ વસાવા,sagai,Morjadi,21-Mar-2026,27-Dec-2026,9313875220,,,,Not Given,10-Jun-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,Visit Time,9-Jun-2026,15-Jun-2026,20-Sep-2026,Not Done,22-Apr-2026,13-Jun-2026,14-Jun-2026,3-Sep-2026,20-Sep-2026,13-Nov-2026,15-Nov-2026,27-Dec-2026,Yes,26
A137040832N,પાર્વતીબેન શંકરભાઈ વસાવા,sagai,Morjadi,24-Mar-2026,30-Dec-2026,9510760745,9313490631,,,Not Given,3-Jun-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,1-Jun-2026,17-Jun-2026,23-Sep-2026,Not Done,25-Apr-2026,16-Jun-2026,17-Jun-2026,6-Sep-2026,23-Sep-2026,16-Nov-2026,18-Nov-2026,30-Dec-2026,No,22
A145959095N,કવિતાબેન રોહિતભાઈ વસાવા,sagai,Morjadi,26-Mar-2026,1-Jan-2027,7862961245,,,,10-Jun-2026,8-Jul-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,8-Jun-2026,19-Jun-2026,25-Sep-2026,Not Done,27-Apr-2026,18-Jun-2026,19-Jun-2026,8-Sep-2026,25-Sep-2026,18-Nov-2026,20-Nov-2026,1-Jan-2027,Yes,19
A120437713N,ઉમીતાબેન અતુલ વસાવા,sagai,Morjadi,29-Mar-2026,4-Jan-2027,7632659056,,,,Not Given,10-Jun-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,8-Jun-2026,22-Jun-2026,28-Sep-2026,Not Done,30-Apr-2026,21-Jun-2026,22-Jun-2026,11-Sep-2026,28-Sep-2026,21-Nov-2026,23-Nov-2026,4-Jan-2027,No,25
A114374409N,યોગીતા શાંતિલાલ વસાવા,sagai,Morjadi,5-Apr-2026,11-Jan-2027,9163802151,,,,Not Given,10-Jun-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,8-Jun-2026,30-Jun-2026,5-Oct-2026,Not Done,7-May-2026,28-Jun-2026,29-Jun-2026,18-Sep-2026,5-Oct-2026,28-Nov-2026,30-Nov-2026,11-Jan-2027,No,25
A135673422N,વસંતા પુરસોતમ વસાવા,sagai,Morjadi,5-Apr-2026,11-Jan-2027,9327956778,,Yes,,Not Given,17-Jun-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,15-Jun-2026,30-Jun-2026,5-Oct-2026,Not Done,7-May-2026,28-Jun-2026,29-Jun-2026,18-Sep-2026,5-Oct-2026,28-Nov-2026,30-Nov-2026,11-Jan-2027,Yes,20
A117138011N,ભંગડીબેન મહેશભાઈ વસાવા,sagai,Morjadi,9-Apr-2026,15-Jan-2027,6352589394,,,,19-Jun-2026,17-Jul-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,15-Jun-2026,24-Jul-2026,14-Oct-2026,Not Done,11-May-2026,2-Jul-2026,3-Jul-2026,22-Sep-2026,9-Oct-2026,2-Dec-2026,4-Dec-2026,15-Jan-2027,No,26
A125316673N,રસિદાબેન હરિસિંગ વસાવા,sagai,Morjadi,9-Apr-2026,15-Jan-2027,9016298182,,,,10-Jun-2026,Not Given,Yes,,Yes,Yes,Yes,Done,Done,Visit Time,,8-Jun-2026,13-Aug-2026,Not Done,Not Done,11-May-2026,2-Jul-2026,3-Jul-2026,22-Sep-2026,9-Oct-2026,2-Dec-2026,4-Dec-2026,15-Jan-2027,No,30
A146028337N,કરીનાબેન ડેવિડભાઈ વસાવા,sagai,Morjadi,11-Apr-2026,17-Jan-2027,9265958022,,Yes,,19-Jun-2026,24-Jul-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,15-Jun-2026,24-Jul-2026,14-Oct-2026,Not Done,13-May-2026,4-Jul-2026,5-Jul-2026,24-Sep-2026,11-Oct-2026,4-Dec-2026,6-Dec-2026,17-Jan-2027,No,22
A119456787N,રંજુલાબેન પ્રવિણભાઈ વસાવા,sagai,Morjadi,17-Apr-2026,23-Jan-2027,9924351117,,Yes,,Not Given,19-Jun-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,15-Jun-2026,17-Jul-2026,19-Oct-2026,Not Done,19-May-2026,10-Jul-2026,11-Jul-2026,30-Sep-2026,17-Oct-2026,10-Dec-2026,12-Dec-2026,23-Jan-2027,No,26
A146093005N,રજીનીકા રાહુલ વસાવા,sagai,Morjadi,19-Apr-2026,25-Jan-2027,6356019668,,,,1-Jul-2026,5-Aug-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,1-Jul-2026,17-Jul-2026,19-Oct-2026,Not Done,21-May-2026,12-Jul-2026,13-Jul-2026,2-Oct-2026,19-Oct-2026,12-Dec-2026,14-Dec-2026,25-Jan-2027,No,20
A114912635N,પુષ્પાબેન નરેશભાઈ વસાવા,sagai,Morjadi,19-Apr-2026,25-Jan-2027,7069052313,9023162391,Yes,,Not Given,1-Jul-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,1-Jul-2026,17-Jul-2026,19-Oct-2026,Not Done,21-May-2026,12-Jul-2026,13-Jul-2026,2-Oct-2026,19-Oct-2026,12-Dec-2026,14-Dec-2026,25-Jan-2027,No,29
A114684570N,સુમિત્રા મહેશભાઈ વસાવા,sagai,Morjadi,1-May-2026,6-Feb-2027,9023568838,,,,7-Jul-2026,11-Aug-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,7-Jul-2026,13-Aug-2026,2-Nov-2026,Not Done,2-Jun-2026,24-Jul-2026,25-Jul-2026,14-Oct-2026,31-Oct-2026,24-Dec-2026,26-Dec-2026,6-Feb-2027,No,26
A113167487N,નયના પ્રતાપ વસાવા,sagai,Morjadi,5-May-2026,10-Feb-2027,8347494069,,,,17-Jun-2026,17-Jul-2026,Yes,,Yes,Yes,Yes,Done,Done,Done,,16-Jun-2026,31-Jul-2026,5-Nov-2026,Not Done,6-Jun-2026,28-Jul-2026,29-Jul-2026,18-Oct-2026,4-Nov-2026,28-Dec-2026,30-Dec-2026,10-Feb-2027,Yes,26
A146129575N,શર્મિલા નરેશ વસાવા,sagai,Morjadi,14-May-2026,19-Feb-2027,9328946530,,,,1-Jul-2026,5-Aug-2026,Yes,,Yes,Yes,Yes,Done,Done,Visit Time,,1-Jul-2026,13-Aug-2026,Not Done,Not Done,15-Jun-2026,6-Aug-2026,7-Aug-2026,27-Oct-2026,13-Nov-2026,6-Jan-2027,8-Jan-2027,19-Feb-2027,No,26
A134108723N,શર્મિલા વિષ્ણુ વસાવા,sagai,Morjadi,15-May-2026,20-Feb-2027,9023598858,,,,15-Jul-2026,19-Aug-2026,Yes,,Yes,Yes,Yes,Done,Done,Visit Time,,15-Jul-2026,13-Aug-2026,Not Done,Not Done,16-Jun-2026,7-Aug-2026,8-Aug-2026,28-Oct-2026,14-Nov-2026,7-Jan-2027,9-Jan-2027,20-Feb-2027,No,24
A118393659N,કરીના બિજેન્દ્ર વસાવા,sagai,Morjadi,23-May-2026,28-Feb-2027,6351324309,,,,Not Given,1-Jul-2026,Yes,,Yes,Yes,Yes,Done,Done,,,1-Jul-2026,11-Sep-2026,Not Done,Not Done,24-Jun-2026,15-Aug-2026,16-Aug-2026,5-Nov-2026,22-Nov-2026,15-Jan-2027,17-Jan-2027,28-Feb-2027,No,24
A123828103N,લતાબેન આષીશભાઈ વસાવા,sagai,Morjadi,26-May-2026,3-Mar-2027,9123887880,,,,7-Jul-2026,11-Aug-2026,Yes,,Yes,Yes,Yes,Done,Done,,,7-Jul-2026,19-Aug-2026,Not Done,Not Done,27-Jun-2026,18-Aug-2026,19-Aug-2026,8-Nov-2026,25-Nov-2026,18-Jan-2027,20-Jan-2027,3-Mar-2027,No,22
A146258594N,સુકમાબેન પ્રમોદભાઈ વસાવા,sagai,Morjadi,2-Jun-2026,10-Mar-2027,9686532555,,,,17-Jul-2026,19-Aug-2026,Yes,,Yes,Yes,Yes,Done,Done,,,18-Jul-2026,11-Sep-2026,Not Done,Not Done,4-Jul-2026,25-Aug-2026,26-Aug-2026,15-Nov-2026,2-Dec-2026,25-Jan-2027,27-Jan-2027,10-Mar-2027,Yes,33
A073907542,દકસા સુમન વસાવા,sagai,Morjadi,7-Jun-2026,15-Mar-2027,7096434682,,Yes,,Not Given,Not Given,Yes,,Yes,Yes,Yes,Done,Done,,,13-Aug-2026,7-Sep-2026,Not Done,Not Done,9-Jul-2026,30-Aug-2026,31-Aug-2026,20-Nov-2026,7-Dec-2026,30-Jan-2027,1-Feb-2027,15-Mar-2027,No,30
A146579050N,રીતાબેન રાકેશભાઈ વસાવા,sagai,Morjadi,15-Jun-2026,23-Mar-2027,9864695005,,,,20-Aug-2026,22-Sep-2026,Yes,,Yes,Yes,Yes,Done,Done,,,17-Aug-2026,9-Sep-2026,Not Done,Not Done,17-Jul-2026,7-Sep-2026,8-Sep-2026,28-Nov-2026,15-Dec-2026,7-Feb-2027,9-Feb-2027,23-Mar-2027,Yes,20
A146499078N,બાહિદીબેન પ્રકાશભાઈ વસાવા,sagai,Morjadi,27-Jun-2026,4-Apr-2027,9823528090,,,,20-Aug-2026,22-Sep-2026,Yes,,Yes,Yes,Yes,Done,Done,,,13-Aug-2026,21-Sep-2026,Not Done,Not Done,29-Jul-2026,19-Sep-2026,20-Sep-2026,10-Dec-2026,27-Dec-2026,19-Feb-2027,21-Feb-2027,4-Apr-2027,No,22
A128095086N,હાંદુ શાંતીલાલ વસાવા,sagai,Morjadi,28-Jun-2026,5-Apr-2027,8780770834,,,,22-Sep-2026,Not Given,Yes,,Yes,Yes,Yes,Done,Done,,,1-Sep-2026,14-Oct-2026,Not Done,Not Done,30-Jul-2026,20-Sep-2026,21-Sep-2026,11-Dec-2026,28-Dec-2026,20-Feb-2027,22-Feb-2027,5-Apr-2027,Yes,32
A115196421N,સંગીતા કિશનભાઇ વસાવા,sagai,Morjadi,5-Jul-2026,12-Apr-2027,8758280685,,,,22-Sep-2026,23-Oct-2026,Yes,,Yes,Yes,Yes,Done,Done,,,21-Sep-2026,5-Oct-2026,Not Done,Not Done,6-Aug-2026,27-Sep-2026,28-Sep-2026,18-Dec-2026,4-Jan-2027,27-Feb-2027,1-Mar-2027,12-Apr-2027,No,40
A146931534N,સવિતાબેન જયેશભાઈ વસાવા,sagai,Morjadi,7-Jul-2026,14-Apr-2027,7861963611,,,,22-Sep-2026,23-Oct-2026,Yes,,Yes,Yes,Yes,Done,Done,,,21-Sep-2026,5-Oct-2026,Not Done,Not Done,8-Aug-2026,29-Sep-2026,30-Sep-2026,20-Dec-2026,6-Jan-2027,1-Mar-2027,3-Mar-2027,14-Apr-2027,No,20
A146823325N,મીનાબેન નિતેશ વસાવા,sagai,Morjadi,13-Jul-2026,20-Apr-2027,6351108526,,,,22-Sep-2026,23-Oct-2026,Yes,,Yes,Yes,Yes,Done,Done,,,7-Sep-2026,14-Oct-2026,Not Done,Not Done,14-Aug-2026,5-Oct-2026,6-Oct-2026,26-Dec-2026,12-Jan-2027,7-Mar-2027,9-Mar-2027,20-Apr-2027,Yes,20
A146881381N,ગુજરાબેન સુહાષભાઈ વસાવા,sagai,Morjadi,16-Jul-2026,23-Apr-2027,9712257751,,,,22-Sep-2026,Not Given,Yes,,Yes,Yes,Yes,Done,Done,,,14-Sep-2026,13-Oct-2026,Not Done,Not Done,17-Aug-2026,8-Oct-2026,9-Oct-2026,29-Dec-2026,15-Jan-2027,10-Mar-2027,12-Mar-2027,23-Apr-2027,Yes,22
A146990667N,નીરમા રમેશ વસાવા,sagai,Morjadi,20-Jul-2026,27-Apr-2027,8452468646,,,,23-Oct-2026,Not Given,No,,Yes,Yes,Yes,Done,Done,,,1-Oct-2026,14-Oct-2026,Not Done,Not Done,21-Aug-2026,12-Oct-2026,13-Oct-2026,2-Jan-2027,19-Jan-2027,14-Mar-2027,16-Mar-2027,27-Apr-2027,No,22
A146771090N,યાશિકાબેન જીગ્નેશભાઈ વસાવા,sagai,Morjadi,25-Jul-2026,2-May-2027,8780770837,,,,14-Oct-2026,Not Given,Yes,,Yes,Yes,Yes,Done,Done,,,7-Sep-2026,19-Oct-2026,Not Done,Not Done,26-Aug-2026,17-Oct-2026,18-Oct-2026,7-Jan-2027,24-Jan-2027,19-Mar-2027,21-Mar-2027,2-May-2027,Yes,20
A127094975N,નિરમા રૂપસિંગ વસાવા,sagai,Morjadi,26-Jul-2026,3-May-2027,6351121726,,Yes,,14-Oct-2026,Not Given,Yes,,Yes,Yes,Yes,Done,Done,,,7-Sep-2026,19-Oct-2026,Not Done,Not Done,27-Aug-2026,18-Oct-2026,19-Oct-2026,8-Jan-2027,25-Jan-2027,20-Mar-2027,22-Mar-2027,3-May-2027,Yes,26
A137156974N,ક્રિષ્નાબેન વિજયભાઈ વસાવા,sagai,Morjadi,4-Aug-2026,12-May-2027,8160000374,,,,23-Oct-2026,Not Given,Yes,,Yes,Yes,Yes,Done,Done,,,8-Oct-2026,30-Oct-2026,Not Done,Not Done,5-Sep-2026,27-Oct-2026,28-Oct-2026,17-Jan-2027,3-Feb-2027,29-Mar-2027,31-Mar-2027,12-May-2027,No,21
A053012952,કમળા અશ્વિન વસાવા,sagai,Morjadi,7-Aug-2026,15-May-2027,6352085236,,,,Not Given,23-Oct-2026,No,,No,No,No,Done,Done,,,24-Oct-2026,2-Nov-2026,Not Done,Not Done,8-Sep-2026,30-Oct-2026,31-Oct-2026,20-Jan-2027,6-Feb-2027,1-Apr-2027,3-Apr-2027,15-May-2027,No,33
A147115616N,ભુમિકા બેન પૃકાશ ભાઈ વસાવા,sagai,Morjadi,7-Aug-2026,15-May-2027,6352802526,,,,23-Oct-2026,Not Given,No,,No,No,No,Done,Done,,,16-Oct-2026,12-Nov-2026,Not Done,Not Done,8-Sep-2026,30-Oct-2026,31-Oct-2026,20-Jan-2027,6-Feb-2027,1-Apr-2027,3-Apr-2027,15-May-2027,No,17
A147047394N,અસ્મિતા બેન જીગ્નેશ ભાઈ વસાવા,sagai,Morjadi,7-Aug-2026,15-May-2027,8200178399,,,,23-Oct-2026,Not Given,No,,No,No,No,Done,Done,,,15-Oct-2026,2-Nov-2026,Not Done,Not Done,8-Sep-2026,30-Oct-2026,31-Oct-2026,20-Jan-2027,6-Feb-2027,1-Apr-2027,3-Apr-2027,15-May-2027,No,22
A111523580N,રવિતાબેન સુરેશભાઈ વસાવા,sagai,Morjadi,9-Aug-2026,17-May-2027,7069478323,,,,4-Nov-2026,Not Given,No,,No,No,No,Missed,Visit Time,,,5-Nov-2026,Not Done,Not Done,Not Done,10-Sep-2026,1-Nov-2026,2-Nov-2026,22-Jan-2027,8-Feb-2027,3-Apr-2027,5-Apr-2027,17-May-2027,No,28
A147230677N,અંગિતાબેન સુનિલભાઈ વસાવા,sagai,Morjadi,18-Aug-2026,26-May-2027,6358963523,,,,4-Oct-2026,Not Given,No,,No,No,No,Done,Done,,,30-Oct-2026,12-Nov-2026,Not Done,Not Done,19-Sep-2026,10-Nov-2026,11-Nov-2026,31-Jan-2027,17-Feb-2027,12-Apr-2027,14-Apr-2027,26-May-2027,No,19
A123098837N,દૂર્ગા બેન અંકેશભાઈ વસાવા,sagai,Morjadi,21-Aug-2026,29-May-2027,9510983152,,,,4-Nov-2026,Not Given,No,,No,No,No,Done,Visit Time,,,11-Nov-2026,Not Done,Not Done,Not Done,22-Sep-2026,13-Nov-2026,14-Nov-2026,3-Feb-2027,20-Feb-2027,15-Apr-2027,17-Apr-2027,29-May-2027,No,25
A110114230N,જયવંતા સુનિલભાઈ વસાવા,sagai,Morjadi,28-Aug-2026,5-Jun-2027,9069996920,,,,23-Oct-2026,Not Given,Yes,,Yes,Yes,Yes,Done,,,,1-Oct-2026,Not Done,Not Done,Not Done,29-Sep-2026,20-Nov-2026,21-Nov-2026,10-Feb-2027,27-Feb-2027,22-Apr-2027,24-Apr-2027,5-Jun-2027,No,23
A116672301N,હાતુબેન ચંટ્રસીંગભાઈ વસાવા,sagai,Morjadi,4-Sep-2026,12-Jun-2027,7069333875,,,,Not Given,13-Nov-2026,No,,No,No,No,Done,,,,13-Nov-2026,Not Done,Not Done,Not Done,6-Oct-2026,27-Nov-2026,28-Nov-2026,17-Feb-2027,6-Mar-2027,29-Apr-2027,1-May-2027,12-Jun-2027,No,26
A147035615N,ભંગડીબેન વિજય ભાઈ વિજય ભાઈ વસાવા,sagai,Morjadi,5-Sep-2026,13-Jun-2027,7016477956,,,,23-Oct-2026,Not Given,Yes,,Yes,Yes,Yes,Done,,,,12-Oct-2026,Not Done,Not Done,Not Done,7-Oct-2026,28-Nov-2026,29-Nov-2026,18-Feb-2027,7-Mar-2027,30-Apr-2027,2-May-2027,13-Jun-2027,No,17
A147230322N,વનિતાબેન શતિષભાઈ વસાવા,sagai,Morjadi,19-Sep-2026,27-Jun-2027,6352836325,6355472374,,,23-Oct-2026,Not Given,No,,No,No,No,Done,,,,29-Oct-2026,Not Done,Not Done,Not Done,21-Oct-2026,12-Dec-2026,13-Dec-2026,4-Mar-2027,21-Mar-2027,14-May-2027,16-May-2027,27-Jun-2027,No,23
A147290643N,સુવૅના બેન નિતેશભાઈ વસાવા,sagai,Morjadi,21-Sep-2026,29-Jun-2027,6352635263,,,,4-Nov-2026,Not Given,No,,No,No,No,Done,,,,1-Nov-2026,Not Done,Not Done,Not Done,23-Oct-2026,14-Dec-2026,15-Dec-2026,6-Mar-2027,23-Mar-2027,16-May-2027,18-May-2027,29-Jun-2027,No,20
A127394538N,અમિતા ભિમસીગભાઈ વસાવા,sagai,Morjadi,21-Sep-2026,29-Jun-2027,9023568569,,,,13-Nov-2026,13-Nov-2026,No,,No,No,No,Done,,,,13-Nov-2026,Not Done,Not Done,Not Done,23-Oct-2026,14-Dec-2026,15-Dec-2026,6-Mar-2027,23-Mar-2027,16-May-2027,18-May-2027,29-Jun-2027,No,26
""".trimIndent()

    fun getInitialMorjadiRecords(): List<PregnantWomanRecord> {
        return parseCsvOrTsvToRecords(RAW_ANC_SHIELD_MORJADI_CSV)
    }

    fun parseCsvOrTsvToRecords(rawText: String): List<PregnantWomanRecord> {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val result = mutableListOf<PregnantWomanRecord>()
        for (line in lines) {
            val delimiter = if (line.contains("\t")) "\t" else if (line.contains("|")) "|" else ","
            val cols = parseDelimitedRow(line, delimiter.first())
            if (cols.size < 6) continue
            val firstCol = cols[0].trim().replace("\"", "")
            if (firstCol.equals("ID", ignoreCase = true) ||
                firstCol.isEmpty() ||
                firstCol.startsWith("Visit Time") ||
                !firstCol.first().isLetterOrDigit()
            ) {
                continue
            }
            val lmpRaw = cols.getOrNull(4)?.trim().orEmpty()
            val windows = TechoFormulas.calculateANCWindows(lmpRaw)
            val eddVal = cols.getOrNull(5)?.trim().orEmpty().ifEmpty { windows.edd }
            val idVal = firstCol
            val severeHbVal = cols.getOrNull(9)?.trim().orEmpty()
            result.add(
                PregnantWomanRecord(
                    id = idVal,
                    name = cols.getOrNull(1)?.trim().orEmpty(),
                    phc = cols.getOrNull(2)?.trim().orEmpty().ifEmpty { "sagai" },
                    sc = cols.getOrNull(3)?.trim().orEmpty().ifEmpty { "Morjadi" },
                    lmp = lmpRaw,
                    edd = eddVal,
                    mobile = cols.getOrNull(6)?.trim().orEmpty(),
                    husbandMobile = cols.getOrNull(7)?.trim().orEmpty().ifEmpty { "-" },
                    moderateHb = cols.getOrNull(8)?.trim().orEmpty(),
                    severeHb = severeHbVal,
                    td1 = cols.getOrNull(10)?.trim().orEmpty().ifEmpty { "Not Given" },
                    td2 = cols.getOrNull(11)?.trim().orEmpty().ifEmpty { "Not Given" },
                    bgRhDone = cols.getOrNull(12)?.trim().orEmpty().ifEmpty { "No" },
                    rhVe = cols.getOrNull(13)?.trim().orEmpty(),
                    hbsAgDone = cols.getOrNull(14)?.trim().orEmpty().ifEmpty { "No" },
                    hivDone = cols.getOrNull(15)?.trim().orEmpty().ifEmpty { "No" },
                    sickleDone = cols.getOrNull(16)?.trim().orEmpty().ifEmpty { "No" },
                    anc1Status = cols.getOrNull(17)?.trim().orEmpty(),
                    anc2Status = cols.getOrNull(18)?.trim().orEmpty(),
                    anc3Status = cols.getOrNull(19)?.trim().orEmpty(),
                    anc4Status = cols.getOrNull(20)?.trim().orEmpty(),
                    techoDate1 = cols.getOrNull(21)?.trim().orEmpty().ifEmpty { "Not Done" },
                    techoDate2 = cols.getOrNull(22)?.trim().orEmpty().ifEmpty { "Not Done" },
                    techoDate3 = cols.getOrNull(23)?.trim().orEmpty().ifEmpty { "Not Done" },
                    techoDate4 = cols.getOrNull(24)?.trim().orEmpty().ifEmpty { "Not Done" },
                    window1Start = cols.getOrNull(25)?.trim().orEmpty().ifEmpty { windows.w1Start },
                    window1End = cols.getOrNull(26)?.trim().orEmpty().ifEmpty { windows.w1End },
                    window2Start = cols.getOrNull(27)?.trim().orEmpty().ifEmpty { windows.w2Start },
                    window2End = cols.getOrNull(28)?.trim().orEmpty().ifEmpty { windows.w2End },
                    window3Start = cols.getOrNull(29)?.trim().orEmpty().ifEmpty { windows.w3Start },
                    window3End = cols.getOrNull(30)?.trim().orEmpty().ifEmpty { windows.w3End },
                    window4Start = cols.getOrNull(31)?.trim().orEmpty().ifEmpty { windows.w4Start },
                    window4End = cols.getOrNull(32)?.trim().orEmpty().ifEmpty { windows.w4End },
                    namoshreeApproved = cols.getOrNull(33)?.trim().orEmpty().ifEmpty { "No" },
                    age = cols.getOrNull(34)?.trim()?.toIntOrNull() ?: 22
                )
            )
        }
        return result
    }

    private fun parseDelimitedRow(line: String, delimiter: Char): List<String> {
        val tokens = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == delimiter && !inQuotes -> {
                    tokens.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(ch)
            }
        }
        tokens.add(sb.toString())
        return tokens
    }

    fun exportRecordsToCsv(records: List<CalculatedWomanData>): String {
        val sb = StringBuilder()
        sb.appendLine(",,,,,,,,,,,,,,,,,Visit Time / Missed / Done,,,,આ તારીખ તમે ટેકો માં નાખેલી છે. Not Done વાળી એન્ટ્રી બાકી છે.,,,,આ બંને તારીખ વચ્ચે એન્ટ્રી કરવી.,,આ બંને તારીખ વચ્ચે એન્ટ્રી કરવી.,,આ બંને તારીખ વચ્ચે એન્ટ્રી કરવી.,,આ બંને તારીખ વચ્ચે એન્ટ્રી કરવી.,,Namoshree Form Approved,Age")
        sb.appendLine("ID,Name,PHC,SC,LMP,EDD,Mobile,Husband Mobile,Moderate Hb(7 to 9.9 gm%),Severe Hb(<7 gm%),TD1,TD2/B,BgRh Test Done,Rh-ve,HbsAg Test Done,HIV Test Done,Sickle Test Done,ANC 1,ANC 2,ANC 3,ANC 4,ANC 1,ANC 2,ANC 3,ANC 4,ANC 1,ANC 1,ANC 2,ANC 2,ANC 3,ANC 3,ANC 4,ANC 4,,")
        for (r in records) {
            val fields = listOf(
                r.id,
                "\"${r.name.replace("\"", "\"\"")}\"",
                r.phc,
                r.sc,
                r.lmp,
                r.edd,
                r.mobile,
                if (r.husbandMobile == "-") "" else r.husbandMobile,
                "\"${r.moderateHb}\"",
                "\"${r.severeHb}\"",
                r.td1,
                r.td2,
                r.bgRhDone,
                r.rhVe,
                r.hbsAgDone,
                r.hivDone,
                r.sickleDone,
                r.anc1Slot.status,
                r.anc2Slot.status,
                r.anc3Slot.status,
                r.anc4Slot.status,
                r.techoDate1,
                r.techoDate2,
                r.techoDate3,
                r.techoDate4,
                r.window1Start,
                r.window1End,
                r.window2Start,
                r.window2End,
                r.window3Start,
                r.window3End,
                r.window4Start,
                r.window4End,
                r.namoshreeApproved,
                r.age.toString()
            )
            sb.appendLine(fields.joinToString(","))
        }
        return sb.toString()
    }
}
