.class public final Lbr/com/corridacerta/Rota77App;
.super Ljava/lang/Object;
.source "Rota77App.java"


# static fields
.field private static ledger:Lbr/com/corridacerta/Rota77Ledger;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static automatic(Landroid/content/Context;)Z
    .locals 2

    .line 21
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "autoAcceptRota77"

    const/4 v1, 0x0

    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p0

    return p0
.end method

.method public static bubble(Landroid/widget/TextView;)V
    .locals 3

    .line 33
    invoke-virtual {p0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    move-result-object v0

    instance-of v1, v0, Lbr/com/corridacerta/CopilotService;

    if-eqz v1, :cond_0

    move-object v1, v0

    check-cast v1, Lbr/com/corridacerta/CopilotService;

    const-string v2, "rota77"

    invoke-static {v1, v2}, Lbr/com/corridacerta/Rota77Acceptor;->isForegroundPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_0

    const/4 v1, 0x1

    goto :goto_0

    :cond_0
    const/4 v1, 0x0

    .line 34
    :goto_0
    if-eqz v1, :cond_2

    invoke-static {v0}, Lbr/com/corridacerta/Rota77App;->automatic(Landroid/content/Context;)Z

    move-result v2

    if-eqz v2, :cond_1

    const-string v2, "AUTO"

    goto :goto_1

    :cond_1
    const-string v2, "PAUSA"

    goto :goto_1

    :cond_2
    const-string v2, "R$"

    :goto_1
    invoke-virtual {p0, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    if-eqz v1, :cond_3

    const/16 v2, 0x9

    goto :goto_2

    :cond_3
    const/16 v2, 0xc

    :goto_2
    int-to-float v2, v2

    invoke-virtual {p0, v2}, Landroid/widget/TextView;->setTextSize(F)V

    .line 35
    if-eqz v1, :cond_4

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77App;->rule(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-direct {v1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v0, ". Toque para pausar ou retomar."

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_3

    :cond_4
    const-string v0, "Corrida Certa"

    :goto_3
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 36
    return-void
.end method

.method public static bubbleToggle(Landroid/content/Context;)V
    .locals 2

    .line 30
    instance-of v0, p0, Landroid/accessibilityservice/AccessibilityService;

    if-eqz v0, :cond_0

    move-object v0, p0

    check-cast v0, Lbr/com/corridacerta/CopilotService;

    const-string v1, "rota77"

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Acceptor;->isForegroundPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->toggle(Landroid/content/Context;)V

    .line 31
    :cond_0
    return-void
.end method

.method public static cleanOffer(Lbr/com/corridacerta/core/Offer;)V
    .locals 2

    .line 24
    const-string v0, "rota77"

    iget-object v1, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string v0, "99Negocia"

    iget-object v1, p0, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string v0, "Negocia77"

    iput-object v0, p0, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    :cond_0
    return-void
.end method

.method public static fee(Landroid/content/Context;)J
    .locals 4

    .line 18
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "rota77MonthlyFeeCents"

    const-wide/16 v1, 0x3a98

    invoke-interface {p0, v0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    const-wide/16 v2, 0x0

    invoke-static {v2, v3, v0, v1}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v0

    return-wide v0
.end method

.method public static goal(Landroid/content/Context;)J
    .locals 4

    .line 20
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "rota77GoalCents"

    const-wide/32 v1, 0x9c40

    invoke-interface {p0, v0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    const-wide/16 v2, 0x0

    invoke-static {v2, v3, v0, v1}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v0

    return-wide v0
.end method

.method public static declared-synchronized ledger(Landroid/content/Context;)Lbr/com/corridacerta/Rota77Ledger;
    .locals 2

    const-class v0, Lbr/com/corridacerta/Rota77App;

    monitor-enter v0

    .line 14
    :try_start_0
    sget-object v1, Lbr/com/corridacerta/Rota77App;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    if-nez v1, :cond_0

    new-instance v1, Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object p0

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Ledger;-><init>(Ljava/io/File;)V

    sput-object v1, Lbr/com/corridacerta/Rota77App;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    sget-object p0, Lbr/com/corridacerta/Rota77App;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Ledger;->importRequestedMorning()V

    sget-object p0, Lbr/com/corridacerta/Rota77App;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Ledger;->importRequestedNov11()V

    :cond_0
    sget-object p0, Lbr/com/corridacerta/Rota77App;->ledger:Lbr/com/corridacerta/Rota77Ledger;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit v0

    return-object p0

    .line 14
    :catchall_0
    move-exception p0

    monitor-exit v0

    throw p0
.end method

.method public static declared-synchronized migrateRule(Landroid/content/Context;)V
    .locals 5

    const-class v0, Lbr/com/corridacerta/Rota77App;

    monitor-enter v0

    .line 15
    :try_start_0
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v1, "rota77StrictRuleVersion"

    const/4 v2, 0x0

    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v1

    const/16 v2, 0x2d

    if-ge v1, v2, :cond_0

    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v1, "rota77MinFareCents"

    const-wide/16 v3, 0x386

    invoke-interface {p0, v1, v3, v4}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v1, "rota77RateMinCents"

    const-wide/16 v3, 0xbf

    invoke-interface {p0, v1, v3, v4}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v1, "rota77StrictRuleVersion"

    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->commit()Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    :cond_0
    monitor-exit v0

    return-void

    .line 15
    :catchall_0
    move-exception p0

    monitor-exit v0

    throw p0
.end method

.method public static minimum(Landroid/content/Context;)J
    .locals 4

    .line 16
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->migrateRule(Landroid/content/Context;)V

    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "rota77MinFareCents"

    const-wide/16 v1, 0x386

    invoke-interface {p0, v0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    const-wide/16 v2, 0x0

    invoke-static {v2, v3, v0, v1}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v0

    return-wide v0
.end method

.method public static modeLabel(Ljava/lang/String;)Ljava/lang/String;
    .locals 8

    .line 41
    const-string v0, "conjunta "

    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v0

    const-string v1, "/km"

    const/4 v2, 0x2

    const/4 v3, 0x1

    const-string v4, " "

    if-eqz v0, :cond_0

    :try_start_0
    invoke-virtual {p0, v4}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    new-instance v5, Ljava/lang/StringBuilder;

    aget-object v6, v0, v3

    invoke-static {v6}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    move-result-wide v6

    invoke-static {v6, v7}, Lbr/com/corridacerta/Rota77App;->money(J)Ljava/lang/String;

    move-result-object v6

    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v6

    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v6, " E "

    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    aget-object v0, v0, v2

    invoke-static {v0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    move-result-wide v6

    invoke-static {v6, v7}, Lbr/com/corridacerta/Rota77App;->money(J)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return-object p0

    :catch_0
    move-exception v0

    :cond_0
    const-string v0, "combinada "

    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_2

    :try_start_1
    invoke-virtual {p0, v4}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    new-instance v4, Ljava/lang/StringBuilder;

    aget-object v3, v0, v3

    invoke-static {v3}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    move-result-wide v5

    invoke-static {v5, v6}, Lbr/com/corridacerta/Rota77App;->money(J)Ljava/lang/String;

    move-result-object v3

    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    invoke-direct {v4, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v3, " ou "

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    aget-object v2, v0, v2

    invoke-static {v2}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    move-result-wide v4

    invoke-static {v4, v5}, Lbr/com/corridacerta/Rota77App;->money(J)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    array-length v0, v0

    const/4 v2, 0x3

    if-le v0, v2, :cond_1

    const-string v0, " \u2022 piso R$1,50/km"

    goto :goto_0

    :cond_1
    const-string v0, ""

    :goto_0
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    return-object p0

    :catch_1
    move-exception v0

    :cond_2
    const-string v0, "todas piso150"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_3

    const-string p0, "Todas com piso R$1,50/km"

    return-object p0

    :cond_3
    const-string v0, "manual"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_4

    const-string p0, "Manual"

    return-object p0

    :cond_4
    const-string v0, "todas"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_5

    const-string p0, "Todas"

    return-object p0

    :cond_5
    const-string v0, "m\u00ednimo "

    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_6

    :try_start_2
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "A partir de "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const/4 v1, 0x7

    invoke-virtual {p0, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-static {v1, v2}, Lbr/com/corridacerta/Rota77App;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_2

    return-object p0

    :catch_2
    move-exception v0

    :cond_6
    return-object p0
.end method

.method public static money(J)Ljava/lang/String;
    .locals 3

    .line 22
    const-string v0, "pt-BR"

    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v0

    long-to-double p0, p0

    const-wide/high16 v1, 0x4059000000000000L    # 100.0

    div-double/2addr p0, v1

    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    filled-new-array {p0}, [Ljava/lang/Object;

    move-result-object p0

    const-string p1, "R$ %.2f"

    invoke-static {v0, p1, p0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static order(Ljava/lang/String;)Ljava/lang/String;
    .locals 4

    .line 23
    const-string v0, "(?:\\bos\\s*[:#-]?\\s*|#\\s*)(\\d{4,})(?!\\d)"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    const-string v0, ""

    move-object v1, v0

    :goto_0
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result v2

    if-nez v2, :cond_0

    return-object v1

    :cond_0
    const/4 v2, 0x1

    invoke-virtual {p0, v2}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_1

    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_1

    return-object v0

    :cond_1
    move-object v1, v2

    goto :goto_0
.end method

.method public static orderFromList(Ljava/util/List;)Ljava/lang/String;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;)",
            "Ljava/lang/String;"
        }
    .end annotation

    .line 25
    const-string v0, "\n"

    invoke-static {v0, p0}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static parseAmount(Ljava/lang/String;)J
    .locals 3

    .line 38
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p0

    const-string v0, "R$"

    const-string v1, ""

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p0

    const-string v0, "\\d{1,6}(?:[.,]\\d{1,2})?"

    invoke-virtual {p0, v0}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_0

    .line 39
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

    return-wide v0

    .line 38
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    const-string v0, "Use um valor como 12,00"

    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public static rateMinimum(Landroid/content/Context;)J
    .locals 4

    .line 17
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->migrateRule(Landroid/content/Context;)V

    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "rota77RateMinCents"

    const-wide/16 v1, 0xbf

    invoke-interface {p0, v0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v0

    const-wide/16 v2, 0x64

    invoke-static {v2, v3, v0, v1}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v0

    return-wide v0
.end method

.method public static redirectLauncher(Landroid/app/Activity;)Z
    .locals 2

    .line 11
    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    move-result-object v0

    const-string v1, "android.intent.action.MAIN"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_0

    const/4 p0, 0x0

    return p0

    .line 12
    :cond_0
    new-instance v0, Landroid/content/Intent;

    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    const-string v1, "br.com.corridacerta.Rota77Dashboard"

    invoke-virtual {v0, p0, v1}, Landroid/content/Intent;->setClassName(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;

    invoke-virtual {p0, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V

    invoke-virtual {p0}, Landroid/app/Activity;->finish()V

    const/4 p0, 0x1

    return p0
.end method

.method public static rule(Landroid/content/Context;)Ljava/lang/String;
    .locals 3

    .line 26
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->automatic(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_0

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Autom\u00e1tico \u2022 a partir de "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->minimum(Landroid/content/Context;)J

    move-result-wide v1

    invoke-static {v1, v2}, Lbr/com/corridacerta/Rota77App;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, " E "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->rateMinimum(Landroid/content/Context;)J

    move-result-wide v1

    invoke-static {v1, v2}, Lbr/com/corridacerta/Rota77App;->money(J)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    const-string v0, "/km \u2022 Santo Ant\u00f4nio, Na\u00e7\u00f5es e Centen\u00e1rio: acima de R$2,20/km"

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    goto :goto_0

    :cond_0
    const-string p0, "Autom\u00e1tico pausado \u2022 escolha manual"

    :goto_0
    return-object p0
.end method

.method public static setAutomatic(Landroid/content/Context;Z)V
    .locals 7

    .line 27
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "autoAcceptRota77"

    invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->ledger(Landroid/content/Context;)Lbr/com/corridacerta/Rota77Ledger;

    move-result-object v1

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->minimum(Landroid/content/Context;)J

    move-result-wide v2

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->rateMinimum(Landroid/content/Context;)J

    move-result-wide v5

    move v4, p1

    invoke-virtual/range {v1 .. v6}, Lbr/com/corridacerta/Rota77Ledger;->modeChanged(JZJ)V

    return-void
.end method

.method public static toggle(Landroid/content/Context;)V
    .locals 2

    .line 28
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->automatic(Landroid/content/Context;)Z

    move-result v0

    xor-int/lit8 v0, v0, 0x1

    invoke-static {p0, v0}, Lbr/com/corridacerta/Rota77App;->setAutomatic(Landroid/content/Context;Z)V

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->rule(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x0

    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p0

    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method public static workDays(Landroid/content/Context;)I
    .locals 2

    .line 19
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const-string v0, "rota77WorkDays"

    const/16 v1, 0x1a

    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result p0

    const/16 v0, 0x1f

    invoke-static {v0, p0}, Ljava/lang/Math;->min(II)I

    move-result p0

    const/4 v0, 0x1

    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    move-result p0

    return p0
.end method
