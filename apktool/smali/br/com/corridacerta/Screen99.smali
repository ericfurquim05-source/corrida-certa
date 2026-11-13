.class public final Lbr/com/corridacerta/Screen99;
.super Ljava/lang/Object;
.source "Screen99.java"


# static fields
.field private static final MONEY:Ljava/lang/String; = "r\\$\\s*([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static after(Ljava/lang/String;Ljava/lang/String;)J
    .locals 1

    .line 7
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-static {p1}, Ljava/util/regex/Pattern;->quote(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    invoke-direct {v0, p1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string p1, "\\s*"

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, "r\\$\\s*([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])"

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object p1

    invoke-virtual {p1, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p1

    if-eqz p1, :cond_0

    const/4 p1, 0x1

    invoke-virtual {p0, p1}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/Screen99;->cents(Ljava/lang/String;)J

    move-result-wide p0

    goto :goto_0

    :cond_0
    const-wide/16 p0, -0x1

    :goto_0
    return-wide p0
.end method

.method private static before(Ljava/lang/String;Ljava/lang/String;)J
    .locals 2

    .line 8
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "r\\$\\s*([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])\\s*"

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {p1}, Ljava/util/regex/Pattern;->quote(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object p1

    invoke-virtual {p1, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p1

    if-eqz p1, :cond_0

    const/4 p1, 0x1

    invoke-virtual {p0, p1}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/Screen99;->cents(Ljava/lang/String;)J

    move-result-wide p0

    goto :goto_0

    :cond_0
    const-wide/16 p0, -0x1

    :goto_0
    return-wide p0
.end method

.method private static cents(Ljava/lang/String;)J
    .locals 3

    .line 6
    :try_start_0
    new-instance v0, Ljava/math/BigDecimal;

    const-string v1, "."

    const-string v2, ""

    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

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

    :catch_0
    move-exception p0

    const-wide/16 v0, -0x1

    return-wide v0
.end method

.method public static parse(Ljava/util/List;Ljava/lang/String;J)Lorg/json/JSONObject;
    .locals 18
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;",
            "Ljava/lang/String;",
            "J)",
            "Lorg/json/JSONObject;"
        }
    .end annotation

    .line 9
    move-object/from16 v0, p1

    const-string v1, " "

    move-object/from16 v2, p0

    invoke-static {v1, v2}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lbr/com/corridacerta/Receipt99;->normalized(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    const-string v2, "seus ganhos"

    invoke-virtual {v1, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v2

    const/4 v3, 0x0

    if-eqz v2, :cond_15

    const-string v2, "ganhos pagos"

    invoke-virtual {v1, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v4

    if-nez v4, :cond_0

    const-string v4, "detalhamento de ganhos"

    invoke-virtual {v1, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v4

    if-nez v4, :cond_0

    const-string v4, "painel de ganhos"

    invoke-virtual {v1, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v4

    if-nez v4, :cond_0

    goto/16 :goto_9

    .line 10
    :cond_0
    invoke-virtual {v1, v2}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v2

    const/4 v4, 0x0

    const/4 v5, 0x1

    const-wide/16 v6, 0x0

    const-wide/16 v8, -0x1

    if-lez v2, :cond_3

    const-string v10, "r\\$\\s*([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])"

    invoke-static {v10}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v10

    invoke-virtual {v1, v4, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v10, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v2

    :cond_1
    :goto_0
    invoke-virtual {v2}, Ljava/util/regex/Matcher;->find()Z

    move-result v10

    if-nez v10, :cond_2

    goto :goto_1

    :cond_2
    cmp-long v10, v8, v6

    if-gez v10, :cond_1

    invoke-virtual {v2, v5}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v8

    invoke-static {v8}, Lbr/com/corridacerta/Screen99;->cents(Ljava/lang/String;)J

    move-result-wide v8

    goto :goto_0

    .line 11
    :cond_3
    :goto_1
    const-string v2, "compensacao"

    const-string v10, "outro"

    const-string v11, "valor da solicitacao"

    const-string v12, "recompensa"

    const-string v13, "gorjeta"

    filled-new-array {v11, v12, v13, v2, v10}, [Ljava/lang/String;

    move-result-object v2

    move v10, v4

    move v13, v5

    move-wide v11, v6

    :goto_2
    const/4 v14, 0x5

    if-lt v10, v14, :cond_13

    .line 12
    cmp-long v2, v8, v6

    if-gez v2, :cond_4

    if-eqz v13, :cond_4

    move-wide v8, v11

    :cond_4
    cmp-long v2, v8, v6

    if-gez v2, :cond_5

    return-object v3

    :cond_5
    if-eqz v13, :cond_6

    cmp-long v2, v8, v11

    if-eqz v2, :cond_6

    return-object v3

    .line 13
    :cond_6
    if-nez v13, :cond_a

    const-string v2, "ganhos pagos em dinheiro"

    invoke-static {v1, v2}, Lbr/com/corridacerta/Screen99;->before(Ljava/lang/String;Ljava/lang/String;)J

    move-result-wide v10

    const-string v4, "ganhos pagos no app"

    invoke-static {v1, v4}, Lbr/com/corridacerta/Screen99;->before(Ljava/lang/String;Ljava/lang/String;)J

    move-result-wide v12

    cmp-long v14, v10, v6

    if-gez v14, :cond_7

    invoke-static {v1, v2}, Lbr/com/corridacerta/Screen99;->after(Ljava/lang/String;Ljava/lang/String;)J

    move-result-wide v10

    :cond_7
    cmp-long v2, v12, v6

    if-gez v2, :cond_8

    invoke-static {v1, v4}, Lbr/com/corridacerta/Screen99;->after(Ljava/lang/String;Ljava/lang/String;)J

    move-result-wide v12

    :cond_8
    cmp-long v2, v10, v6

    if-ltz v2, :cond_9

    cmp-long v2, v12, v6

    if-ltz v2, :cond_9

    add-long/2addr v10, v12

    cmp-long v2, v10, v8

    if-eqz v2, :cond_a

    :cond_9
    return-object v3

    .line 14
    :cond_a
    new-instance v2, Lorg/json/JSONObject;

    invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V

    const-string v4, "cents"

    invoke-virtual {v2, v4, v8, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v2

    const-string v4, "observed_at"

    move-wide/from16 v14, p2

    invoke-virtual {v2, v4, v14, v15}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v2

    if-nez v0, :cond_b

    const-string v4, "unknown"

    goto :goto_3

    :cond_b
    move-object v4, v0

    :goto_3
    const-string v6, "period"

    invoke-virtual {v2, v6, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v2

    .line 15
    const-string v4, "day"

    invoke-virtual {v4, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    const/4 v6, 0x2

    if-eqz v0, :cond_f

    const-string v0, "(?<![0-9])([0-3]?[0-9])[/.-]([01]?[0-9])[/.-](20[0-9]{2})(?![0-9])"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    invoke-virtual {v0, v1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v0

    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    move-result v7

    if-eqz v7, :cond_c

    sget-object v7, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    const/4 v8, 0x3

    invoke-virtual {v0, v8}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v0, v6}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v9

    invoke-static {v9}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v9

    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v9

    invoke-virtual {v0, v5}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v0

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    filled-new-array {v8, v9, v0}, [Ljava/lang/Object;

    move-result-object v0

    const-string v8, "%s-%02d-%02d"

    invoke-static {v7, v8, v0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    goto :goto_4

    :cond_c
    const-string v0, "\\bhoje\\b"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    invoke-virtual {v0, v1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v0

    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    move-result v0

    if-eqz v0, :cond_d

    invoke-static/range {p2 .. p3}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v0

    goto :goto_4

    :cond_d
    move-object v0, v3

    .line 16
    :goto_4
    if-eqz v0, :cond_e

    :try_start_0
    invoke-static {v0}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    invoke-static/range {p2 .. p3}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v0, v7}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v7
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    if-lez v7, :cond_e

    goto :goto_5

    :catch_0
    move-exception v0

    goto :goto_5

    .line 17
    :cond_e
    move-object v3, v0

    :cond_f
    :goto_5
    if-eqz v3, :cond_10

    invoke-virtual {v2, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 18
    :cond_10
    const-string v0, "(?<![0-9])([0-9]+)\\s+solicitacoes|solicitacoes\\s+([0-9]+)"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    invoke-virtual {v0, v1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v0

    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    move-result v1

    if-eqz v1, :cond_12

    :try_start_1
    const-string v1, "rides"

    invoke-virtual {v0, v5}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v3

    if-eqz v3, :cond_11

    invoke-virtual {v0, v5}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v0

    goto :goto_6

    :cond_11
    invoke-virtual {v0, v6}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v0

    :goto_6
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v0

    invoke-virtual {v2, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_7

    :catch_1
    move-exception v0

    .line 19
    :cond_12
    :goto_7
    return-object v2

    .line 11
    :cond_13
    move-wide/from16 v14, p2

    aget-object v4, v2, v10

    invoke-static {v1, v4}, Lbr/com/corridacerta/Screen99;->after(Ljava/lang/String;Ljava/lang/String;)J

    move-result-wide v16

    cmp-long v4, v16, v6

    if-gez v4, :cond_14

    const/4 v13, 0x0

    goto :goto_8

    :cond_14
    add-long v11, v11, v16

    :goto_8
    add-int/lit8 v10, v10, 0x1

    const/4 v4, 0x0

    goto/16 :goto_2

    .line 9
    :cond_15
    :goto_9
    return-object v3
.end method
