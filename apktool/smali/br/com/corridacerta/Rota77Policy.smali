.class public final Lbr/com/corridacerta/Rota77Policy;
.super Ljava/lang/Object;
.source "Rota77Policy.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lbr/com/corridacerta/Rota77Policy$CaptureGate;,
        Lbr/com/corridacerta/Rota77Policy$Gate;
    }
.end annotation


# static fields
.field private static final ACCEPT:Ljava/util/regex/Pattern;

.field public static final AUTO_MIN_CENTS:J = 0x4b0L

.field private static final MONEY_ONLY:Ljava/util/regex/Pattern;

.field private static final RATE:Ljava/util/regex/Pattern;

.field private static final TRIP:Ljava/util/regex/Pattern;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 9
    const-string v0, "^(?:aceitar(?: (?:corrida|viagem|solicitacao|chamada))?(?: por r\\$ ?\\d{1,6}(?:[.,]\\d{2})?)?|aceite|toque para aceitar)(?:\\s*\\(?\\d{1,3}\\s*(?:s|seg|segundos)?\\)?)?$"

    const/4 v1, 0x2

    invoke-static {v0, v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;I)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/Rota77Policy;->ACCEPT:Ljava/util/regex/Pattern;

    .line 10
    const-string v0, "\\b(iniciar (?:corrida|viagem)|finalizar (?:corrida|viagem)|passageiro a bordo|a caminho do passageiro|indo buscar|cheguei ao local|confirmar embarque)\\b"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/Rota77Policy;->TRIP:Ljava/util/regex/Pattern;

    .line 18
    const-string v0, "^r\\$\\s*(\\d{1,6}(?:[.,]\\d{2})?)$"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/Rota77Policy;->MONEY_ONLY:Ljava/util/regex/Pattern;

    .line 39
    const-string v0, "r\\$\\s*(\\d{1,3}(?:[.,]\\d{1,2})?)\\s*(?:/|por)\\s*km\\b"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/Rota77Policy;->RATE:Ljava/util/regex/Pattern;

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static acceptLabel(Ljava/lang/CharSequence;)Ljava/lang/String;
    .locals 2

    .line 63
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "\\s+#\\d{4,}$"

    const-string v1, ""

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceFirst(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "aceitar(?=por|corrida|viagem)"

    const-string v1, "aceitar "

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "por r$ "

    invoke-static {v0}, Ljava/util/regex/Matcher;->quoteReplacement(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "por\\s*r\\$\\s*"

    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "^(aceitar(?: corrida| viagem)?) r\\$\\s*"

    const-string v1, "$1 por r\\$ "

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceFirst(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "\\(\\s*(\\d{1,3})\\s*\\)"

    const-string v1, "($1)"

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "\\s+00:(\\d{2})$"

    const-string v1, " ($1)"

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceFirst(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static alwaysGreen(D)Z
    .locals 2

    .line 61
    invoke-static {p0, p1}, Ljava/lang/Double;->isNaN(D)Z

    move-result v0

    if-nez v0, :cond_0

    invoke-static {p0, p1}, Ljava/lang/Double;->isInfinite(D)Z

    move-result v0

    if-nez v0, :cond_0

    const-wide v0, 0x3ffccccccc88149dL    # 1.799999999

    cmpl-double p0, p0, v0

    if-ltz p0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method public static areaRateAllowed(D)Z
    .locals 2

    .line 51
    invoke-static {p0, p1}, Ljava/lang/Double;->isNaN(D)Z

    move-result v0

    if-nez v0, :cond_0

    invoke-static {p0, p1}, Ljava/lang/Double;->isInfinite(D)Z

    move-result v0

    if-nez v0, :cond_0

    const-wide v0, 0x40019999a70592e7L    # 2.2000001

    cmpl-double p0, p0, v0

    if-lez p0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method public static autoFare(J)Z
    .locals 2

    .line 37
    const-wide/16 v0, 0x4b0

    invoke-static {p0, p1, v0, v1}, Lbr/com/corridacerta/Rota77Policy;->autoFare(JJ)Z

    move-result p0

    return p0
.end method

.method public static autoFare(JJ)Z
    .locals 3

    .line 38
    const-wide/16 v0, 0x0

    cmp-long v2, p0, v0

    if-ltz v2, :cond_0

    cmp-long v0, p2, v0

    if-ltz v0, :cond_0

    cmp-long p0, p0, p2

    if-ltz p0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method public static buttonFareCents(Ljava/lang/String;)J
    .locals 3

    .line 24
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->isAccept(Ljava/lang/CharSequence;)Z

    move-result v0

    const-wide/16 v1, -0x1

    if-nez v0, :cond_0

    return-wide v1

    .line 25
    :cond_0
    const-string v0, "\\bpor r\\$\\s*(\\d{1,6}(?:[.,]\\d{2})?)"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->acceptLabel(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    .line 26
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result v0

    if-eqz v0, :cond_1

    const/4 v0, 0x1

    invoke-virtual {p0, v0}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->parseMoney(Ljava/lang/String;)J

    move-result-wide v1

    :cond_1
    return-wide v1
.end method

.method public static eligible(JJDJ)Z
    .locals 4

    .line 53
    const-wide/16 v0, 0x0

    cmp-long v2, p0, v0

    const/4 v3, 0x0

    if-ltz v2, :cond_4

    cmp-long v2, p2, v0

    if-ltz v2, :cond_4

    cmp-long v0, p6, v0

    if-gez v0, :cond_0

    goto :goto_1

    .line 54
    :cond_0
    invoke-static {p4, p5}, Ljava/lang/Double;->isNaN(D)Z

    move-result v0

    if-nez v0, :cond_3

    invoke-static {p4, p5}, Ljava/lang/Double;->isInfinite(D)Z

    move-result v0

    if-nez v0, :cond_3

    const-wide/high16 v0, 0x4059000000000000L    # 100.0

    mul-double/2addr p4, v0

    const-wide v0, 0x4062bfffffca501bL    # 149.9999999

    cmpg-double v0, p4, v0

    if-gez v0, :cond_1

    goto :goto_0

    .line 55
    :cond_1
    cmp-long p0, p0, p2

    if-ltz p0, :cond_2

    long-to-double p0, p6

    const-wide p2, 0x3e7ad7f29abcaf48L    # 1.0E-7

    sub-double/2addr p0, p2

    cmpl-double p0, p4, p0

    if-ltz p0, :cond_2

    const/4 p0, 0x1

    return p0

    :cond_2
    return v3

    .line 54
    :cond_3
    :goto_0
    return v3

    .line 53
    :cond_4
    :goto_1
    return v3
.end method

.method public static fingerprint(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 80
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "\\b(aceitar(?: (?:corrida|viagem|solicitacao|chamada))?|aceite)\\s*\\(?\\d{1,3}(?:\\s*(?:s|seg|segundos))?\\)?"

    const-string v1, "$1"

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "\\b\\d{1,2}:\\d{2}\\b"

    const-string v1, ""

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "\\b\\d+\\s*(?:s|seg|segundos)\\b"

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "\\(\\d+\\)"

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static hasRate(Ljava/util/List;)Z
    .locals 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;)Z"
        }
    .end annotation

    .line 40
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :cond_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-nez v0, :cond_1

    const/4 p0, 0x0

    return p0

    :cond_1
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    sget-object v1, Lbr/com/corridacerta/Rota77Policy;->RATE:Ljava/util/regex/Pattern;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v1, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v0

    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    move-result v0

    if-eqz v0, :cond_0

    const/4 p0, 0x1

    return p0
.end method

.method public static isAccept(Ljava/lang/CharSequence;)Z
    .locals 1

    .line 65
    sget-object v0, Lbr/com/corridacerta/Rota77Policy;->ACCEPT:Ljava/util/regex/Pattern;

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->acceptLabel(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->matches()Z

    move-result p0

    return p0
.end method

.method public static isFinishAction(Ljava/lang/CharSequence;)Z
    .locals 1

    .line 77
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "(?:finalizar|encerrar) (?:corrida|viagem)"

    invoke-virtual {p0, v0}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result p0

    return p0
.end method

.method public static isFinishScreen(Ljava/lang/CharSequence;)Z
    .locals 5

    .line 78
    const/4 v0, 0x0

    if-nez p0, :cond_0

    return v0

    :cond_0
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object p0

    const-string v1, "\\r?\\n"

    invoke-virtual {p0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object p0

    array-length v1, p0

    move v2, v0

    :goto_0
    if-lt v2, v1, :cond_1

    return v0

    :cond_1
    aget-object v3, p0, v2

    invoke-static {v3}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v3

    const-string v4, "(?:avaliar|avalie|avaliacao (?:do|da)) (?:o |a )?(?:cliente|passageiro|passageira)(?:[.!?:]| com estrelas)?"

    invoke-virtual {v3, v4}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_3

    const-string v4, "(?:de|dar) (?:uma )?nota (?:ao|para o) (?:cliente|passageiro)"

    invoke-virtual {v3, v4}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :cond_2

    goto :goto_1

    :cond_2
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    :cond_3
    :goto_1
    const/4 p0, 0x1

    return p0
.end method

.method public static isTrip(Ljava/lang/CharSequence;)Z
    .locals 1

    .line 76
    sget-object v0, Lbr/com/corridacerta/Rota77Policy;->TRIP:Ljava/util/regex/Pattern;

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p0

    return p0
.end method

.method public static liveOffer(Ljava/util/List;)Z
    .locals 10
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;)Z"
        }
    .end annotation

    .line 64
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v0

    const/4 v1, 0x0

    move v2, v1

    move v3, v2

    :cond_0
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    const/4 v5, 0x1

    if-nez v4, :cond_2

    if-eqz v2, :cond_1

    if-eqz v3, :cond_1

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->hasRate(Ljava/util/List;)Z

    move-result p0

    if-eqz p0, :cond_1

    return v5

    :cond_1
    return v1

    :cond_2
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/String;

    invoke-static {v4}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v6

    invoke-static {v6}, Lbr/com/corridacerta/Rota77Policy;->isAccept(Ljava/lang/CharSequence;)Z

    move-result v7

    if-eqz v7, :cond_3

    return v5

    :cond_3
    const-string v7, "recusar(?: corrida)?"

    invoke-virtual {v6, v7}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v6

    if-eqz v6, :cond_4

    move v2, v5

    :cond_4
    invoke-static {v4}, Lbr/com/corridacerta/Rota77Policy;->moneyLabelCents(Ljava/lang/String;)J

    move-result-wide v6

    const-wide/16 v8, 0x0

    cmp-long v4, v6, v8

    if-ltz v4, :cond_0

    move v3, v5

    goto :goto_0
.end method

.method public static livePlatform(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 0

    .line 58
    if-eqz p0, :cond_0

    if-eqz p1, :cond_0

    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method public static manualArea(Ljava/lang/CharSequence;)Z
    .locals 1

    .line 50
    const-string v0, "\\b(?:santo[\\s\\p{Pd}]+antonio|nacoes|centenario)\\b"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p0

    return p0
.end method

.method public static moneyLabelCents(Ljava/lang/String;)J
    .locals 2

    .line 29
    sget-object v0, Lbr/com/corridacerta/Rota77Policy;->MONEY_ONLY:Ljava/util/regex/Pattern;

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    .line 30
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->matches()Z

    move-result v0

    if-eqz v0, :cond_0

    const/4 v0, 0x1

    invoke-virtual {p0, v0}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->parseMoney(Ljava/lang/String;)J

    move-result-wide v0

    goto :goto_0

    :cond_0
    const-wide/16 v0, -0x1

    :goto_0
    return-wide v0
.end method

.method public static needsImageFallback(ZZZ)Z
    .locals 0

    .line 74
    if-nez p0, :cond_1

    if-eqz p1, :cond_0

    if-eqz p2, :cond_1

    :cond_0
    const/4 p0, 0x0

    return p0

    :cond_1
    const/4 p0, 0x1

    return p0
.end method

.method public static normalize(Ljava/lang/CharSequence;)Ljava/lang/String;
    .locals 3

    .line 12
    const-string v0, ""

    if-nez p0, :cond_0

    return-object v0

    .line 13
    :cond_0
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object p0

    sget-object v1, Ljava/text/Normalizer$Form;->NFD:Ljava/text/Normalizer$Form;

    invoke-static {p0, v1}, Ljava/text/Normalizer;->normalize(Ljava/lang/CharSequence;Ljava/text/Normalizer$Form;)Ljava/lang/String;

    move-result-object p0

    .line 14
    const-string v1, "\\p{M}"

    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const/16 v1, 0xa0

    const/16 v2, 0x20

    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object p0

    const-string v1, "[\\u200B-\\u200F\\uFEFF]"

    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    .line 15
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object p0

    const-string v0, "\\s+"

    const-string v1, " "

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p0

    .line 13
    return-object p0
.end method

.method public static offerEvidence(Ljava/util/List;)Z
    .locals 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;)Z"
        }
    .end annotation

    .line 68
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :cond_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-nez v0, :cond_1

    .line 71
    const/4 p0, 0x0

    return p0

    .line 68
    :cond_1
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v0

    .line 69
    invoke-static {v0}, Lbr/com/corridacerta/Rota77Policy;->isAccept(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_2

    const-string v1, "recusar(?: corrida)?"

    invoke-virtual {v0, v1}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_2

    sget-object v1, Lbr/com/corridacerta/Rota77Policy;->RATE:Ljava/util/regex/Pattern;

    invoke-virtual {v1, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v0

    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    move-result v0

    if-eqz v0, :cond_0

    :cond_2
    const/4 p0, 0x1

    return p0
.end method

.method private static parseMoney(Ljava/lang/String;)J
    .locals 3

    .line 20
    :try_start_0
    new-instance v0, Ljava/math/BigDecimal;

    const/16 v1, 0x2c

    const/16 v2, 0x2e

    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object p0

    invoke-direct {v0, p0}, Ljava/math/BigDecimal;-><init>(Ljava/lang/String;)V

    const/4 p0, 0x2

    invoke-virtual {v0, p0}, Ljava/math/BigDecimal;->movePointRight(I)Ljava/math/BigDecimal;

    move-result-object p0

    invoke-virtual {p0}, Ljava/math/BigDecimal;->longValueExact()J

    move-result-wide v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-wide v0

    .line 21
    :catch_0
    move-exception p0

    const-wide/16 v0, -0x1

    return-wide v0
.end method

.method public static rateLabel(Ljava/lang/String;)D
    .locals 2

    .line 41
    invoke-static {p0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->uniqueRate(Ljava/util/List;)D

    move-result-wide v0

    return-wide v0
.end method

.method public static uniqueFareCents(Ljava/util/List;)J
    .locals 9
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;)J"
        }
    .end annotation

    .line 33
    nop

    .line 34
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    const-wide/16 v0, -0x1

    move-wide v2, v0

    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-nez v4, :cond_0

    .line 35
    return-wide v2

    .line 34
    :cond_0
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/String;

    invoke-static {v4}, Lbr/com/corridacerta/Rota77Policy;->moneyLabelCents(Ljava/lang/String;)J

    move-result-wide v4

    const-wide/16 v6, 0x0

    cmp-long v8, v4, v6

    if-gez v8, :cond_1

    goto :goto_0

    :cond_1
    cmp-long v6, v2, v6

    if-ltz v6, :cond_2

    cmp-long v2, v2, v4

    if-eqz v2, :cond_2

    return-wide v0

    :cond_2
    move-wide v2, v4

    goto :goto_0
.end method

.method public static uniqueRate(Ljava/util/List;)D
    .locals 9
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;)D"
        }
    .end annotation

    .line 43
    nop

    .line 44
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    const-wide/high16 v0, 0x7ff8000000000000L    # Double.NaN

    move-wide v2, v0

    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-nez v4, :cond_0

    .line 48
    return-wide v2

    .line 44
    :cond_0
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/String;

    sget-object v5, Lbr/com/corridacerta/Rota77Policy;->RATE:Ljava/util/regex/Pattern;

    invoke-static {v4}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v5, v4}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v4

    :goto_1
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->find()Z

    move-result v5

    if-nez v5, :cond_1

    goto :goto_0

    .line 45
    :cond_1
    const/4 v5, 0x1

    :try_start_0
    invoke-virtual {v4, v5}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v5

    const/16 v6, 0x2c

    const/16 v7, 0x2e

    invoke-virtual {v5, v6, v7}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object v5

    invoke-static {v5}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v5
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 46
    invoke-static {v2, v3}, Ljava/lang/Double;->isNaN(D)Z

    move-result v7

    if-nez v7, :cond_2

    sub-double/2addr v2, v5

    invoke-static {v2, v3}, Ljava/lang/Math;->abs(D)D

    move-result-wide v2

    const-wide v7, 0x3e112e0be826d695L    # 1.0E-9

    cmpl-double v2, v2, v7

    if-lez v2, :cond_2

    return-wide v0

    :cond_2
    move-wide v2, v5

    goto :goto_1

    .line 45
    :catch_0
    move-exception p0

    return-wide v0
.end method
