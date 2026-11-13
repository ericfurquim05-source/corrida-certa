.class public final Lbr/com/corridacerta/Rota77Finance;
.super Ljava/lang/Object;
.source "Rota77Finance.java"


# instance fields
.field private final backup:Ljava/io/File;

.field private data:Lorg/json/JSONObject;

.field private final file:Ljava/io/File;

.field private recovered:Z


# direct methods
.method public constructor <init>(Ljava/io/File;JJ)V
    .locals 3

    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-virtual {p1}, Ljava/io/File;->mkdirs()Z

    new-instance v0, Ljava/io/File;

    const-string v1, "rota77_finance_v1.json"

    invoke-direct {v0, p1, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    new-instance v0, Ljava/io/File;

    const-string v1, "rota77_finance_v1.bak"

    invoke-direct {v0, p1, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->backup:Ljava/io/File;

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-virtual {p1}, Ljava/io/File;->exists()Z

    move-result p1

    const/4 v0, 0x1

    if-nez p1, :cond_1

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Finance;->backup:Ljava/io/File;

    invoke-virtual {p1}, Ljava/io/File;->exists()Z

    move-result p1

    if-eqz p1, :cond_0

    goto :goto_0

    :cond_0
    new-instance p1, Lorg/json/JSONObject;

    invoke-direct {p1}, Lorg/json/JSONObject;-><init>()V

    const-string v1, "schema"

    invoke-virtual {p1, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object p1

    const-string v0, "start_day"

    invoke-static {p2, p3}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {p1, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p1

    new-instance v0, Lorg/json/JSONObject;

    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V

    const-string v1, "days"

    invoke-virtual {p1, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p1

    new-instance v0, Lorg/json/JSONArray;

    invoke-direct {v0}, Lorg/json/JSONArray;-><init>()V

    new-instance v1, Lorg/json/JSONObject;

    invoke-direct {v1}, Lorg/json/JSONObject;-><init>()V

    const-string v2, "effective"

    invoke-static {p2, p3}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {v1, v2, p2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "weekly_cents"

    const v1, 0x186a0

    invoke-virtual {p2, p3, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "tank_cents"

    const/16 v1, 0x558c

    invoke-virtual {p2, p3, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "tank_litres"

    const-wide/high16 v1, 0x4042000000000000L    # 36.0

    invoke-virtual {p2, p3, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "tank_km"

    const-wide v1, 0x4078600000000000L    # 390.0

    invoke-virtual {p2, p3, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "monthly_cents"

    invoke-virtual {p2, p3, p4, p5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p2

    invoke-virtual {v0, p2}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    move-result-object p2

    const-string p3, "profiles"

    invoke-virtual {p1, p3, p2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p1

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Finance;->save()V

    goto :goto_1

    :cond_1
    :goto_0
    :try_start_0
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->read(Ljava/io/File;)Lorg/json/JSONObject;

    move-result-object p1

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    :catch_0
    move-exception p1

    :try_start_1
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Finance;->backup:Ljava/io/File;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->read(Ljava/io/File;)Lorg/json/JSONObject;

    move-result-object p1

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    iput-boolean v0, p0, Lbr/com/corridacerta/Rota77Finance;->recovered:Z
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    :goto_1
    return-void

    :catch_1
    move-exception p1

    new-instance p2, Ljava/lang/IllegalStateException;

    const-string p3, "Financeiro n\u00e3o p\u00f4de ser lido; arquivos preservados"

    invoke-direct {p2, p3, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    throw p2
.end method

.method private static csvLine(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/String;Lorg/json/JSONObject;Z)V
    .locals 7

    .line 30
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const/16 v0, 0x3b

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object p1

    const/16 v1, 0x2c

    invoke-virtual {p2, v0, v1}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p1, "other_income_cents"

    const-string p2, "income_cents"

    const-string v2, "rota_cents"

    const-string v3, "other99_cents"

    filled-new-array {v2, v3, p1, p2}, [Ljava/lang/String;

    move-result-object p1

    const/4 p2, 0x0

    move v2, p2

    :goto_0
    const/4 v3, 0x4

    if-lt v2, v3, :cond_6

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v3, ""

    if-eqz p4, :cond_0

    sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    const-string v4, "km"

    invoke-virtual {p3, v4}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v4

    invoke-static {v4, v5}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v4

    filled-new-array {v4}, [Ljava/lang/Object;

    move-result-object v4

    const-string v5, "%.2f"

    invoke-static {v2, v5, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    const/16 v4, 0x2e

    invoke-virtual {v2, v4, v1}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object v1

    goto :goto_1

    :cond_0
    move-object v1, v3

    :goto_1
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object p1

    if-eqz p4, :cond_1

    const-string v1, "fuel_cents"

    invoke-virtual {p3, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-static {v1, v2}, Lbr/com/corridacerta/Rota77Finance;->money(J)Ljava/lang/String;

    move-result-object v1

    goto :goto_2

    :cond_1
    move-object v1, v3

    :goto_2
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string p1, "rent_cents"

    const-string v1, "fee_cents"

    filled-new-array {p1, v1}, [Ljava/lang/String;

    move-result-object v4

    :goto_3
    const/4 p1, 0x2

    if-lt p2, p1, :cond_5

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object p1

    if-eqz p4, :cond_2

    const-string p2, "extra_cents"

    invoke-virtual {p3, p2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-static {v1, v2}, Lbr/com/corridacerta/Rota77Finance;->money(J)Ljava/lang/String;

    move-result-object p2

    goto :goto_4

    :cond_2
    move-object p2, v3

    :goto_4
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object p0

    const-string p1, "cost_cents"

    invoke-virtual {p3, p1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide p1

    invoke-static {p1, p2}, Lbr/com/corridacerta/Rota77Finance;->money(J)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object p0

    if-eqz p4, :cond_3

    const-string p1, "balance_cents"

    invoke-virtual {p3, p1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide p1

    invoke-static {p1, p2}, Lbr/com/corridacerta/Rota77Finance;->money(J)Ljava/lang/String;

    move-result-object p1

    goto :goto_5

    :cond_3
    move-object p1, v3

    :goto_5
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object p0

    if-eqz p4, :cond_4

    const-string p1, "after_fuel_cents"

    invoke-virtual {p3, p1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide p1

    invoke-static {p1, p2}, Lbr/com/corridacerta/Rota77Finance;->money(J)Ljava/lang/String;

    move-result-object v3

    :cond_4
    invoke-virtual {p0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    const-string p1, "\r\n"

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    return-void

    :cond_5
    aget-object p1, v4, p2

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {p3, p1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    invoke-static {v5, v6}, Lbr/com/corridacerta/Rota77Finance;->money(J)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    add-int/lit8 p2, p2, 0x1

    goto :goto_3

    :cond_6
    aget-object v3, p1, v2

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {p3, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    invoke-static {v5, v6}, Lbr/com/corridacerta/Rota77Finance;->money(J)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    add-int/lit8 v2, v2, 0x1

    goto/16 :goto_0
.end method

.method public static fuel(DLorg/json/JSONObject;)J
    .locals 2

    .line 18
    const-string v0, "tank_cents"

    invoke-virtual {p2, v0}, Lorg/json/JSONObject;->getLong(Ljava/lang/String;)J

    move-result-wide v0

    long-to-double v0, v0

    mul-double/2addr p0, v0

    const-string v0, "tank_km"

    invoke-virtual {p2, v0}, Lorg/json/JSONObject;->getDouble(Ljava/lang/String;)D

    move-result-wide v0

    div-double/2addr p0, v0

    invoke-static {p0, p1}, Ljava/lang/Math;->round(D)J

    move-result-wide p0

    return-wide p0
.end method

.method private static money(J)Ljava/lang/String;
    .locals 3

    .line 29
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    long-to-double p0, p0

    const-wide/high16 v1, 0x4059000000000000L    # 100.0

    div-double/2addr p0, v1

    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    filled-new-array {p0}, [Ljava/lang/Object;

    move-result-object p0

    const-string p1, "%.2f"

    invoke-static {v0, p1, p0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    const/16 p1, 0x2e

    const/16 v0, 0x2c

    invoke-virtual {p0, p1, v0}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static monthlyDaily(JLjava/lang/String;)J
    .locals 6

    .line 20
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    invoke-static {p2}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->setTimeInMillis(J)V

    const/4 p2, 0x5

    invoke-virtual {v0, p2}, Ljava/util/Calendar;->getActualMaximum(I)I

    move-result v1

    invoke-virtual {v0, p2}, Ljava/util/Calendar;->get(I)I

    move-result p2

    int-to-long v2, p2

    mul-long/2addr v2, p0

    long-to-double v2, v2

    int-to-double v0, v1

    div-double/2addr v2, v0

    invoke-static {v2, v3}, Ljava/lang/Math;->round(D)J

    move-result-wide v2

    add-int/lit8 p2, p2, -0x1

    int-to-long v4, p2

    mul-long/2addr p0, v4

    long-to-double p0, p0

    div-double/2addr p0, v0

    invoke-static {p0, p1}, Ljava/lang/Math;->round(D)J

    move-result-wide p0

    sub-long/2addr v2, p0

    return-wide v2
.end method

.method public static next(Ljava/lang/String;)Ljava/lang/String;
    .locals 3

    .line 10
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->setTimeInMillis(J)V

    const/4 p0, 0x5

    const/4 v1, 0x1

    invoke-virtual {v0, p0, v1}, Ljava/util/Calendar;->add(II)V

    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private static read(Ljava/io/File;)Lorg/json/JSONObject;
    .locals 3
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Exception;
        }
    .end annotation

    .line 7
    new-instance v0, Lorg/json/JSONObject;

    new-instance v1, Ljava/lang/String;

    invoke-virtual {p0}, Ljava/io/File;->toPath()Ljava/nio/file/Path;

    move-result-object p0

    invoke-static {p0}, Ljava/nio/file/Files;->readAllBytes(Ljava/nio/file/Path;)[B

    move-result-object p0

    sget-object v2, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-direct {v1, p0, v2}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    invoke-direct {v0, v1}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V

    const-string p0, "schema"

    invoke-virtual {v0, p0}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result p0

    const/4 v1, 0x1

    if-ne p0, v1, :cond_0

    const-string p0, "days"

    invoke-virtual {v0, p0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object p0

    if-eqz p0, :cond_0

    const-string p0, "profiles"

    invoke-virtual {v0, p0}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object p0

    if-eqz p0, :cond_0

    return-object v0

    :cond_0
    new-instance p0, Ljava/io/IOException;

    const-string v0, "Formato inv\u00e1lido"

    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public static rentalDaily(JLjava/lang/String;Ljava/lang/String;)J
    .locals 4

    .line 19
    sget-object v0, Ljava/time/temporal/ChronoUnit;->DAYS:Ljava/time/temporal/ChronoUnit;

    invoke-static {p2}, Ljava/time/LocalDate;->parse(Ljava/lang/CharSequence;)Ljava/time/LocalDate;

    move-result-object p2

    invoke-static {p3}, Ljava/time/LocalDate;->parse(Ljava/lang/CharSequence;)Ljava/time/LocalDate;

    move-result-object p3

    invoke-virtual {v0, p2, p3}, Ljava/time/temporal/ChronoUnit;->between(Ljava/time/temporal/Temporal;Ljava/time/temporal/Temporal;)J

    move-result-wide p2

    const-wide/16 v0, 0x0

    invoke-static {v0, v1, p2, p3}, Ljava/lang/Math;->max(JJ)J

    move-result-wide p2

    const-wide/16 v0, 0x7

    rem-long/2addr p2, v0

    const-wide/16 v0, 0x1

    add-long/2addr v0, p2

    mul-long/2addr v0, p0

    long-to-double v0, v0

    const-wide/high16 v2, 0x401c000000000000L    # 7.0

    div-double/2addr v0, v2

    invoke-static {v0, v1}, Ljava/lang/Math;->round(D)J

    move-result-wide v0

    mul-long/2addr p0, p2

    long-to-double p0, p0

    div-double/2addr p0, v2

    invoke-static {p0, p1}, Ljava/lang/Math;->round(D)J

    move-result-wide p0

    sub-long/2addr v0, p0

    return-wide v0
.end method

.method private save()V
    .locals 7

    .line 8
    new-instance v0, Ljava/io/File;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, ".tmp"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    const/4 v1, 0x0

    :try_start_0
    new-instance v2, Ljava/io/FileOutputStream;

    invoke-direct {v2, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    :try_start_1
    iget-object v3, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    invoke-virtual {v3}, Lorg/json/JSONObject;->toString()Ljava/lang/String;

    move-result-object v3

    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {v3, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/io/FileOutputStream;->write([B)V

    invoke-virtual {v2}, Ljava/io/FileOutputStream;->getFD()Ljava/io/FileDescriptor;

    move-result-object v3

    invoke-virtual {v3}, Ljava/io/FileDescriptor;->sync()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :try_start_2
    invoke-virtual {v2}, Ljava/io/FileOutputStream;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    :try_start_3
    iget-object v1, p0, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    move-result v1

    const/4 v2, 0x1

    const/4 v3, 0x0

    if-eqz v1, :cond_0

    iget-boolean v1, p0, Lbr/com/corridacerta/Rota77Finance;->recovered:Z

    if-nez v1, :cond_0

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-virtual {v1}, Ljava/io/File;->toPath()Ljava/nio/file/Path;

    move-result-object v1

    iget-object v4, p0, Lbr/com/corridacerta/Rota77Finance;->backup:Ljava/io/File;

    invoke-virtual {v4}, Ljava/io/File;->toPath()Ljava/nio/file/Path;

    move-result-object v4

    new-array v5, v2, [Ljava/nio/file/CopyOption;

    sget-object v6, Ljava/nio/file/StandardCopyOption;->REPLACE_EXISTING:Ljava/nio/file/StandardCopyOption;

    aput-object v6, v5, v3

    invoke-static {v1, v4, v5}, Ljava/nio/file/Files;->copy(Ljava/nio/file/Path;Ljava/nio/file/Path;[Ljava/nio/file/CopyOption;)Ljava/nio/file/Path;
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1

    :cond_0
    :try_start_4
    invoke-virtual {v0}, Ljava/io/File;->toPath()Ljava/nio/file/Path;

    move-result-object v1

    iget-object v4, p0, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-virtual {v4}, Ljava/io/File;->toPath()Ljava/nio/file/Path;

    move-result-object v4

    const/4 v5, 0x2

    new-array v5, v5, [Ljava/nio/file/CopyOption;

    sget-object v6, Ljava/nio/file/StandardCopyOption;->ATOMIC_MOVE:Ljava/nio/file/StandardCopyOption;

    aput-object v6, v5, v3

    sget-object v6, Ljava/nio/file/StandardCopyOption;->REPLACE_EXISTING:Ljava/nio/file/StandardCopyOption;

    aput-object v6, v5, v2

    invoke-static {v1, v4, v5}, Ljava/nio/file/Files;->move(Ljava/nio/file/Path;Ljava/nio/file/Path;[Ljava/nio/file/CopyOption;)Ljava/nio/file/Path;
    :try_end_4
    .catch Ljava/nio/file/AtomicMoveNotSupportedException; {:try_start_4 .. :try_end_4} :catch_0
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_1

    goto :goto_0

    :catch_0
    move-exception v1

    :try_start_5
    invoke-virtual {v0}, Ljava/io/File;->toPath()Ljava/nio/file/Path;

    move-result-object v0

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-virtual {v1}, Ljava/io/File;->toPath()Ljava/nio/file/Path;

    move-result-object v1

    new-array v2, v2, [Ljava/nio/file/CopyOption;

    sget-object v4, Ljava/nio/file/StandardCopyOption;->REPLACE_EXISTING:Ljava/nio/file/StandardCopyOption;

    aput-object v4, v2, v3

    invoke-static {v0, v1, v2}, Ljava/nio/file/Files;->move(Ljava/nio/file/Path;Ljava/nio/file/Path;[Ljava/nio/file/CopyOption;)Ljava/nio/file/Path;

    :goto_0
    iput-boolean v3, p0, Lbr/com/corridacerta/Rota77Finance;->recovered:Z
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_1

    return-void

    :catchall_0
    move-exception v0

    move-object v1, v0

    :try_start_6
    invoke-virtual {v2}, Ljava/io/FileOutputStream;->close()V

    throw v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    :catchall_1
    move-exception v0

    if-eqz v1, :cond_2

    if-eq v1, v0, :cond_1

    :try_start_7
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_1
    move-object v0, v1

    :cond_2
    throw v0
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_1

    :catch_1
    move-exception v0

    new-instance v1, Ljava/lang/IllegalStateException;

    const-string v2, "N\u00e3o foi poss\u00edvel salvar o financeiro"

    invoke-direct {v1, v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    throw v1
.end method

.method public static time(Ljava/lang/String;)J
    .locals 3

    .line 9
    :try_start_0
    new-instance v0, Ljava/text/SimpleDateFormat;

    const-string v1, "yyyy-MM-dd"

    sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-direct {v0, v1, v2}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Ljava/text/SimpleDateFormat;->setLenient(Z)V

    invoke-virtual {v0, p0}, Ljava/text/SimpleDateFormat;->parse(Ljava/lang/String;)Ljava/util/Date;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_0

    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object p0

    invoke-virtual {p0, v1}, Ljava/util/Calendar;->setTime(Ljava/util/Date;)V

    const/16 v0, 0xb

    const/16 v1, 0xc

    invoke-virtual {p0, v0, v1}, Ljava/util/Calendar;->set(II)V

    invoke-virtual {p0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v0

    return-wide v0

    :cond_0
    new-instance p0, Ljava/lang/Exception;

    invoke-direct {p0}, Ljava/lang/Exception;-><init>()V

    throw p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    move-exception p0

    new-instance p0, Ljava/lang/IllegalArgumentException;

    const-string v0, "Data inv\u00e1lida"

    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0
.end method


# virtual methods
.method public declared-synchronized configure(Ljava/lang/String;Ljava/lang/String;JJDDJ)V
    .locals 3

    monitor-enter p0

    .line 13
    :try_start_0
    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    invoke-static {p2}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    const-wide/16 v0, 0x0

    cmp-long v2, p3, v0

    if-ltz v2, :cond_3

    cmp-long v2, p5, v0

    if-lez v2, :cond_3

    cmp-long v0, p11, v0

    if-ltz v0, :cond_3

    invoke-static {p7, p8}, Lbr/com/corridacerta/Rota77Ledger;->validKm(D)Z

    move-result v0

    if-eqz v0, :cond_3

    const-wide/16 v0, 0x0

    cmpg-double v2, p7, v0

    if-lez v2, :cond_3

    invoke-static {p9, p10}, Lbr/com/corridacerta/Rota77Ledger;->validKm(D)Z

    move-result v2

    if-eqz v2, :cond_3

    cmpg-double v0, p9, v0

    if-lez v0, :cond_3

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "start_day"

    invoke-virtual {v0, v1, p2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    iget-object p2, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v0, "profiles"

    invoke-virtual {p2, v0}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object p2

    new-instance v0, Lorg/json/JSONObject;

    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V

    const-string v1, "effective"

    invoke-virtual {v0, v1, p1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "weekly_cents"

    invoke-virtual {v0, v1, p3, p4}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p3

    const-string p4, "tank_cents"

    invoke-virtual {p3, p4, p5, p6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p3

    const-string p4, "tank_litres"

    invoke-virtual {p3, p4, p7, p8}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object p3

    const-string p4, "tank_km"

    invoke-virtual {p3, p4, p9, p10}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object p3

    const-string p4, "monthly_cents"

    invoke-virtual {p3, p4, p11, p12}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p3

    const/4 p4, 0x0

    move p5, p4

    :goto_0
    invoke-virtual {p2}, Lorg/json/JSONArray;->length()I

    move-result p6

    if-lt p5, p6, :cond_0

    goto :goto_1

    :cond_0
    invoke-virtual {p2, p5}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object p6

    const-string p7, "effective"

    invoke-virtual {p6, p7}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p6

    invoke-virtual {p1, p6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p6

    if-eqz p6, :cond_2

    invoke-virtual {p2, p5, p3}, Lorg/json/JSONArray;->put(ILjava/lang/Object;)Lorg/json/JSONArray;

    const/4 p4, 0x1

    :goto_1
    if-nez p4, :cond_1

    invoke-virtual {p2, p3}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    :cond_1
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Finance;->save()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-void

    :cond_2
    add-int/lit8 p5, p5, 0x1

    goto :goto_0

    :cond_3
    :try_start_1
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string p2, "Confere os custos e o consumo"

    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public declared-synchronized covering(Ljava/lang/String;)Lorg/json/JSONObject;
    .locals 4

    monitor-enter p0

    .line 24
    :try_start_0
    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Finance;->periods()Lorg/json/JSONArray;

    move-result-object v0

    const/4 v1, 0x0

    :goto_0
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-lt v1, v2, :cond_0

    monitor-exit p0

    const/4 p1, 0x0

    return-object p1

    :cond_0
    :try_start_1
    invoke-virtual {v0, v1}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "start"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {p1, v3}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v3

    if-ltz v3, :cond_1

    const-string v3, "end"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {p1, v3}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    if-gtz v3, :cond_1

    monitor-exit p0

    return-object v2

    :cond_1
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 24
    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public declared-synchronized csv(Ljava/lang/String;Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Ljava/lang/String;
    .locals 7

    monitor-enter p0

    .line 31
    :try_start_0
    invoke-virtual {p0, p1, p2, p3}, Lbr/com/corridacerta/Rota77Finance;->month(Ljava/lang/String;Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "\ufeffData_ou_periodo;Situacao;Rota_R$;99_R$;Uber_e_outras_R$;Receita_total_R$;Km_totais;Combustivel_R$;Aluguel_R$;Rota_rateado_R$;Outras_despesas_R$;Custos_R$;Sobra_estimada_R$;Sobra_apos_gasolina_R$\r\n"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v3, "-01"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    :goto_0
    invoke-virtual {v2, p1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v3

    const/4 v4, 0x1

    if-eqz v3, :cond_5

    invoke-virtual {v2, p2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v3

    if-lez v3, :cond_0

    goto/16 :goto_4

    :cond_0
    invoke-virtual {p0, v2}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v3

    if-eqz v3, :cond_2

    const-string v5, "start"

    invoke-virtual {v3, v5}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v2, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_4

    const-string v5, "end"

    invoke-virtual {v3, v5}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5, p2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v5

    if-gtz v5, :cond_4

    new-instance v5, Ljava/lang/StringBuilder;

    const-string v6, "start"

    invoke-virtual {v3, v6}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v6

    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v6, " a "

    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v6, "end"

    invoke-virtual {v3, v6}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    const-string v6, "estimated"

    invoke-virtual {v3, v6}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v6

    if-eqz v6, :cond_1

    const-string v6, "PERIODO: km e combust\u00edvel estimados"

    goto :goto_1

    :cond_1
    const-string v6, "PERIODO: totais informados"

    :goto_1
    invoke-static {v1, v5, v6, v3, v4}, Lbr/com/corridacerta/Rota77Finance;->csvLine(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/String;Lorg/json/JSONObject;Z)V

    goto :goto_3

    :cond_2
    iget-object v3, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v4, "start_day"

    invoke-virtual {v3, v4}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v3

    if-ltz v3, :cond_4

    invoke-virtual {p0, v2, p3}, Lbr/com/corridacerta/Rota77Finance;->day(Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "saved"

    invoke-virtual {v3, v4}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_3

    const-string v4, "Receitas e km informados, custos estimados"

    goto :goto_2

    :cond_3
    const-string v4, "INCOMPLETO: receitas parciais, km/despesas pendentes"

    :goto_2
    const-string v5, "saved"

    invoke-virtual {v3, v5}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v5

    invoke-static {v1, v2, v4, v3, v5}, Lbr/com/corridacerta/Rota77Finance;->csvLine(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/String;Lorg/json/JSONObject;Z)V

    :cond_4
    :goto_3
    invoke-static {v2}, Lbr/com/corridacerta/Rota77Finance;->next(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    goto/16 :goto_0

    :cond_5
    :goto_4
    new-instance p2, Ljava/lang/StringBuilder;

    const-string p3, "TOTAL_"

    invoke-direct {p2, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const-string p2, "missing_days"

    invoke-virtual {v0, p2}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result p2

    if-lez p2, :cond_6

    const-string p2, "PARCIAL: dias incompletos"

    goto :goto_5

    :cond_6
    const-string p2, "Total com custos estimados"

    :goto_5
    const-string p3, "missing_days"

    invoke-virtual {v0, p3}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result p3

    if-nez p3, :cond_7

    goto :goto_6

    :cond_7
    const/4 v4, 0x0

    :goto_6
    invoke-static {v1, p1, p2, v0, v4}, Lbr/com/corridacerta/Rota77Finance;->csvLine(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/String;Lorg/json/JSONObject;Z)V

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-object p1

    .line 31
    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public declared-synchronized day(Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;
    .locals 26

    move-object/from16 v1, p0

    move-object/from16 v0, p1

    monitor-enter p0

    .line 21
    :try_start_0
    invoke-virtual/range {p0 .. p1}, Lbr/com/corridacerta/Rota77Finance;->entry(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "costs"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :cond_0

    const-string v3, "costs"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v3

    goto :goto_0

    :cond_0
    invoke-virtual/range {p0 .. p1}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v3

    :goto_0
    const-string v4, "saved_at"

    invoke-virtual {v2, v4}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_1

    const-string v5, "rota_cents"

    invoke-virtual {v2, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    goto :goto_1

    :cond_1
    invoke-static/range {p1 .. p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    move-result-wide v5

    const/4 v7, 0x0

    move-object/from16 v8, p2

    invoke-virtual {v8, v5, v6, v7}, Lbr/com/corridacerta/Rota77Ledger;->production(JLjava/lang/String;)Lorg/json/JSONObject;

    move-result-object v5

    const-string v6, "estimated_cents"

    invoke-virtual {v5, v6}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    :goto_1
    const-string v7, "other99_cents"

    invoke-virtual {v2, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    add-long/2addr v7, v5

    const-string v9, "other_income_cents"

    invoke-virtual {v2, v9}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v9

    add-long/2addr v7, v9

    iget-object v9, v1, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v10, "start_day"

    invoke-virtual {v9, v10}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v0, v9}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v9

    if-ltz v9, :cond_2

    const/4 v9, 0x1

    goto :goto_2

    :cond_2
    const/4 v9, 0x0

    :goto_2
    if-eqz v9, :cond_3

    const-string v14, "weekly_cents"

    invoke-virtual {v3, v14}, Lorg/json/JSONObject;->getLong(Ljava/lang/String;)J

    move-result-wide v14

    iget-object v10, v1, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v11, "start_day"

    invoke-virtual {v10, v11}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v10

    invoke-static {v14, v15, v10, v0}, Lbr/com/corridacerta/Rota77Finance;->rentalDaily(JLjava/lang/String;Ljava/lang/String;)J

    move-result-wide v10

    goto :goto_3

    :cond_3
    const-wide/16 v10, 0x0

    :goto_3
    if-eqz v9, :cond_4

    const-string v9, "monthly_cents"

    invoke-virtual {v3, v9}, Lorg/json/JSONObject;->getLong(Ljava/lang/String;)J

    move-result-wide v14

    invoke-static {v14, v15, v0}, Lbr/com/corridacerta/Rota77Finance;->monthlyDaily(JLjava/lang/String;)J

    move-result-wide v14

    goto :goto_4

    :cond_4
    const-wide/16 v14, 0x0

    :goto_4
    invoke-virtual/range {p0 .. p1}, Lbr/com/corridacerta/Rota77Finance;->odometer(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v9

    const-string v12, "end"

    invoke-virtual {v9, v12}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v12

    if-eqz v12, :cond_5

    const-string v12, "end"

    invoke-virtual {v9, v12}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v12

    move-wide/from16 v18, v7

    const-string v7, "start"

    invoke-virtual {v9, v7}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v7

    sub-double/2addr v12, v7

    goto :goto_5

    :cond_5
    move-wide/from16 v18, v7

    const-string v7, "km"

    const-wide/16 v12, 0x0

    invoke-virtual {v2, v7, v12, v13}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;D)D

    move-result-wide v12

    :goto_5
    if-nez v4, :cond_7

    const-string v7, "end"

    invoke-virtual {v9, v7}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v7

    if-eqz v7, :cond_6

    goto :goto_6

    :cond_6
    const-wide/16 v7, 0x0

    goto :goto_7

    :cond_7
    :goto_6
    invoke-static {v12, v13, v3}, Lbr/com/corridacerta/Rota77Finance;->fuel(DLorg/json/JSONObject;)J

    move-result-wide v7

    :goto_7
    move-object/from16 v16, v3

    const-string v3, "extra_cents"

    move-wide/from16 v20, v12

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    add-long v22, v7, v10

    add-long v22, v22, v14

    move-wide/from16 v24, v14

    add-long v14, v22, v12

    .line 22
    iget-object v3, v1, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-virtual {v3}, Ljava/io/File;->getParentFile()Ljava/io/File;

    move-result-object v3

    move-object/from16 v17, v3

    new-instance v3, Lorg/json/JSONObject;

    invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V

    move-wide/from16 v22, v14

    const-string v14, "odometer"

    invoke-virtual {v3, v14, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v3

    const-string v14, "km_known"

    if-nez v4, :cond_8

    const-string v15, "end"

    invoke-virtual {v9, v15}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v9

    if-nez v9, :cond_8

    const/4 v9, 0x0

    goto :goto_8

    :cond_8
    const/4 v9, 0x1

    :goto_8
    invoke-virtual {v3, v14, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v3

    const-string v9, "day"

    invoke-virtual {v3, v9, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v3

    const-string v9, "saved"

    invoke-virtual {v3, v9, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "rota_cents"

    invoke-virtual {v3, v4, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "other99_cents"

    const-string v5, "other99_cents"

    invoke-virtual {v2, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    invoke-virtual {v3, v4, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "other_income_cents"

    const-string v5, "other_income_cents"

    invoke-virtual {v2, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    invoke-virtual {v3, v4, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "income_cents"

    move-wide/from16 v5, v18

    invoke-virtual {v3, v4, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "km"

    move-wide/from16 v14, v20

    invoke-virtual {v3, v4, v14, v15}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "fuel_cents"

    invoke-virtual {v3, v4, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "rent_cents"

    invoke-virtual {v3, v4, v10, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "fee_cents"

    move-wide/from16 v14, v24

    invoke-virtual {v3, v4, v14, v15}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "extra_cents"

    invoke-virtual {v3, v4, v12, v13}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "cost_cents"

    move-wide/from16 v9, v22

    invoke-virtual {v3, v4, v9, v10}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "after_fuel_cents"

    sub-long v7, v5, v7

    invoke-virtual {v3, v4, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "balance_cents"

    sub-long v7, v5, v9

    invoke-virtual {v3, v4, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "costs"

    move-object/from16 v5, v16

    invoke-virtual {v3, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v3

    move-object/from16 v4, v17

    invoke-static {v4, v0, v2, v3}, Lbr/com/corridacerta/Receipt99;->supplement(Ljava/io/File;Ljava/lang/String;Lorg/json/JSONObject;Lorg/json/JSONObject;)Lorg/json/JSONObject;

    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-object v0

    .line 20
    :catchall_0
    move-exception v0

    monitor-exit p0

    throw v0
.end method

.method public declared-synchronized entry(Ljava/lang/String;)Lorg/json/JSONObject;
    .locals 2

    monitor-enter p0

    .line 14
    :try_start_0
    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "days"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    invoke-virtual {v0, p1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object p1

    if-nez p1, :cond_0

    new-instance p1, Lorg/json/JSONObject;

    invoke-direct {p1}, Lorg/json/JSONObject;-><init>()V

    goto :goto_0

    :cond_0
    new-instance v0, Lorg/json/JSONObject;

    invoke-virtual {p1}, Lorg/json/JSONObject;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {v0, p1}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    move-object p1, v0

    :goto_0
    monitor-exit p0

    return-object p1

    .line 14
    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public declared-synchronized importRequestedWeek(Ljava/lang/String;)V
    .locals 20

    move-object/from16 v4, p0

    monitor-enter p0

    .line 27
    :try_start_0
    iget-object v0, v4, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "import_eric_20261109"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    if-eqz v0, :cond_0

    monitor-exit p0

    return-void

    :cond_0
    :try_start_1
    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Finance;->periods()Lorg/json/JSONArray;

    move-result-object v0

    const/4 v1, 0x0

    move v2, v1

    :goto_0
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    const/4 v13, 0x1

    if-lt v1, v3, :cond_3

    if-nez v2, :cond_1

    :try_start_2
    const-string v2, "eric-week-2026-11-05"

    const-string v3, "2026-11-05"

    const-string v0, "2026-11-08"

    const-wide v15, 0x408fe00000000000L    # 1020.0

    const/16 v17, 0x1

    const-wide/16 v5, 0x40d8

    const-wide/32 v7, 0x1e334

    const-wide/16 v9, 0x3db8

    const-wide/32 v11, 0xdfbd

    const-wide/32 v18, 0xea60

    move v1, v13

    move-wide/from16 v13, v18

    move-object/from16 v1, p0

    move-object v4, v0

    invoke-virtual/range {v1 .. v17}, Lbr/com/corridacerta/Rota77Finance;->putPeriod(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJJJJDZ)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    const/4 v15, 0x1

    move-object/from16 v14, p0

    goto :goto_1

    .line 27
    :catchall_0
    move-exception v0

    move-object/from16 v14, p0

    goto/16 :goto_2

    .line 27
    :cond_1
    move-object/from16 v14, p0

    :try_start_3
    iget-object v0, v14, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "requested_week_conflict"

    const/4 v15, 0x1

    invoke-virtual {v0, v1, v15}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    :goto_1
    invoke-virtual/range {p0 .. p1}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "weekly_cents"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    const-wide/32 v3, 0x186a0

    cmp-long v1, v1, v3

    if-eqz v1, :cond_2

    iget-object v1, v14, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "start_day"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    const-string v1, "tank_cents"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v6

    const-string v1, "tank_litres"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v8

    const-string v1, "tank_km"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v10

    const-string v1, "monthly_cents"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    const-wide/32 v4, 0x186a0

    move-object/from16 v1, p0

    move-object/from16 v2, p1

    invoke-virtual/range {v1 .. v13}, Lbr/com/corridacerta/Rota77Finance;->configure(Ljava/lang/String;Ljava/lang/String;JJDDJ)V

    :cond_2
    iget-object v0, v14, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "import_eric_20261109"

    invoke-virtual {v0, v1, v15}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Finance;->save()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    monitor-exit p0

    return-void

    :cond_3
    move-object v14, v4

    move v15, v13

    :try_start_4
    invoke-virtual {v0, v1}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "2026-11-05"

    const-string v5, "end"

    invoke-virtual {v3, v5}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v4, v5}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v4

    if-gtz v4, :cond_4

    const-string v4, "2026-11-08"

    const-string v5, "start"

    invoke-virtual {v3, v5}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v4, v3}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    if-ltz v3, :cond_4

    move v2, v15

    :cond_4
    add-int/lit8 v1, v1, 0x1

    move-object v4, v14

    goto/16 :goto_0

    .line 27
    :catchall_1
    move-exception v0

    goto :goto_2

    :catchall_2
    move-exception v0

    move-object v14, v4

    :goto_2
    monitor-exit p0

    throw v0
.end method

.method public declared-synchronized month(Ljava/lang/String;Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;
    .locals 30

    move-object/from16 v1, p0

    move-object/from16 v0, p1

    move-object/from16 v2, p2

    monitor-enter p0

    .line 28
    :try_start_0
    const-string v3, "\\d{4}-\\d{2}"

    invoke-virtual {v0, v3}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :cond_5

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-static/range {p1 .. p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v4

    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v4, "-01"

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-static {v3}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    const/4 v4, 0x0

    const-wide/16 v5, 0x0

    const-wide/16 v7, 0x0

    move v15, v4

    move/from16 v16, v15

    move-wide v9, v5

    move-wide v11, v9

    move-wide v13, v11

    move-wide/from16 v17, v13

    move-wide/from16 v19, v17

    move-wide/from16 v21, v19

    move-wide/from16 v23, v7

    move-wide/from16 v7, v21

    :goto_0
    invoke-virtual {v3, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v25

    if-eqz v25, :cond_4

    invoke-virtual {v3, v2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v25

    if-lez v25, :cond_0

    move/from16 v25, v15

    goto/16 :goto_2

    :cond_0
    invoke-virtual {v1, v3}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-eqz v0, :cond_2

    move/from16 v25, v15

    const-string v15, "start"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v3, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v15

    if-eqz v15, :cond_3

    const-string v15, "end"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v15, v2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v15

    if-gtz v15, :cond_3

    const-string v15, "income_cents"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v5, v5, v26

    const-string v15, "rota_cents"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v13, v13, v26

    const-string v15, "other99_cents"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v11, v11, v26

    const-string v15, "other_income_cents"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v9, v9, v26

    const-string v15, "fuel_cents"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v7, v7, v26

    const-string v15, "rent_cents"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v21, v21, v26

    const-string v15, "fee_cents"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v19, v19, v26

    const-string v15, "extra_cents"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v17, v17, v26

    const-string v15, "km"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v26

    move-wide/from16 v28, v7

    move-wide/from16 v7, v23

    add-double v23, v7, v26

    const-string v7, "days"

    invoke-virtual {v0, v7}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v7

    add-int/2addr v4, v7

    const-string v7, "estimated"

    invoke-virtual {v0, v7}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_1

    add-int/lit8 v16, v16, 0x1

    :cond_1
    move/from16 v15, v25

    move-wide/from16 v7, v28

    goto :goto_1

    :cond_2
    move/from16 v25, v15

    iget-object v0, v1, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v15, "start_day"

    invoke-virtual {v0, v15}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v3, v0}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-ltz v0, :cond_3

    move-object/from16 v0, p3

    invoke-virtual {v1, v3, v0}, Lbr/com/corridacerta/Rota77Finance;->day(Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;

    move-result-object v15

    const-string v0, "income_cents"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v5, v5, v26

    const-string v0, "rota_cents"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v13, v13, v26

    const-string v0, "other99_cents"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v11, v11, v26

    const-string v0, "other_income_cents"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v9, v9, v26

    const-string v0, "fuel_cents"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v7, v7, v26

    const-string v0, "rent_cents"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v21, v21, v26

    const-string v0, "fee_cents"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v19, v19, v26

    const-string v0, "extra_cents"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v26

    add-long v17, v17, v26

    const-string v0, "km"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v26

    add-double v23, v23, v26

    add-int/lit8 v4, v4, 0x1

    const-string v0, "saved"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_3

    add-int/lit8 v15, v25, 0x1

    goto :goto_1

    :cond_3
    move/from16 v15, v25

    :goto_1
    invoke-static {v3}, Lbr/com/corridacerta/Rota77Finance;->next(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    move-object/from16 v0, p1

    goto/16 :goto_0

    :cond_4
    move/from16 v25, v15

    :goto_2
    add-long v2, v7, v21

    add-long v2, v2, v19

    add-long v2, v2, v17

    new-instance v0, Lorg/json/JSONObject;

    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V

    const-string v15, "income_cents"

    invoke-virtual {v0, v15, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v15, "fuel_cents"

    invoke-virtual {v0, v15, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v15, "rent_cents"

    move-wide/from16 v26, v9

    move-wide/from16 v9, v21

    invoke-virtual {v0, v15, v9, v10}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v9, "fee_cents"

    move-wide/from16 v21, v11

    move-wide/from16 v10, v19

    invoke-virtual {v0, v9, v10, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v9, "extra_cents"

    move-wide/from16 v10, v17

    invoke-virtual {v0, v9, v10, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v9, "cost_cents"

    invoke-virtual {v0, v9, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v9, "balance_cents"

    sub-long v2, v5, v2

    invoke-virtual {v0, v9, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "after_fuel_cents"

    sub-long/2addr v5, v7

    invoke-virtual {v0, v2, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "km"

    move-wide/from16 v7, v23

    invoke-virtual {v0, v2, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "days"

    invoke-virtual {v0, v2, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "missing_days"

    move/from16 v15, v25

    invoke-virtual {v0, v2, v15}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "estimated_periods"

    move/from16 v4, v16

    invoke-virtual {v0, v2, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "rota_cents"

    invoke-virtual {v0, v2, v13, v14}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "other99_cents"

    move-wide/from16 v5, v21

    invoke-virtual {v0, v2, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "other_income_cents"

    move-wide/from16 v5, v26

    invoke-virtual {v0, v2, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-object v0

    :cond_5
    :try_start_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v2, "M\u00eas inv\u00e1lido"

    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    :catchall_0
    move-exception v0

    monitor-exit p0

    throw v0
.end method

.method public declared-synchronized odometer(Ljava/lang/String;)Lorg/json/JSONObject;
    .locals 2

    monitor-enter p0

    .line 16
    :try_start_0
    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "odometers"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-nez v0, :cond_0

    const/4 p1, 0x0

    goto :goto_0

    :cond_0
    invoke-virtual {v0, p1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object p1

    :goto_0
    if-nez p1, :cond_1

    new-instance p1, Lorg/json/JSONObject;

    invoke-direct {p1}, Lorg/json/JSONObject;-><init>()V

    goto :goto_1

    :cond_1
    new-instance v0, Lorg/json/JSONObject;

    invoke-virtual {p1}, Lorg/json/JSONObject;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {v0, p1}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    move-object p1, v0

    :goto_1
    monitor-exit p0

    return-object p1

    .line 16
    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public declared-synchronized odometer(Ljava/lang/String;DD)V
    .locals 3

    monitor-enter p0

    .line 17
    :try_start_0
    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-nez v0, :cond_5

    invoke-static {p2, p3}, Lbr/com/corridacerta/Rota77Ledger;->validKm(D)Z

    move-result v0

    if-eqz v0, :cond_4

    invoke-static {p4, p5}, Ljava/lang/Double;->isNaN(D)Z

    move-result v0

    if-nez v0, :cond_0

    invoke-static {p4, p5}, Lbr/com/corridacerta/Rota77Ledger;->validKm(D)Z

    move-result v0

    if-eqz v0, :cond_4

    cmpg-double v0, p4, p2

    if-ltz v0, :cond_4

    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "odometers"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-nez v0, :cond_1

    new-instance v0, Lorg/json/JSONObject;

    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "odometers"

    invoke-virtual {v1, v2, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    :cond_1
    new-instance v1, Lorg/json/JSONObject;

    invoke-direct {v1}, Lorg/json/JSONObject;-><init>()V

    const-string v2, "start"

    invoke-virtual {v1, v2, p2, p3}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v1

    invoke-static {p4, p5}, Ljava/lang/Double;->isNaN(D)Z

    move-result v2

    if-nez v2, :cond_2

    const-string v2, "end"

    invoke-virtual {v1, v2, p4, p5}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    :cond_2
    invoke-virtual {v0, p1, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "days"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    invoke-virtual {v0, p1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object p1

    if-eqz p1, :cond_3

    const-string v0, "end"

    invoke-virtual {v1, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_3

    const-string v0, "km"

    sub-double/2addr p4, p2

    invoke-virtual {p1, v0, p4, p5}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    :cond_3
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Finance;->save()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-void

    :cond_4
    :try_start_1
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string p2, "Hod\u00f4metro final deve ser maior ou igual ao inicial"

    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    :goto_0
    throw p1

    :cond_5
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string p2, "Dia coberto por per\u00edodo; edite o per\u00edodo"

    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    goto :goto_0

    .line 17
    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public declared-synchronized periods()Lorg/json/JSONArray;
    .locals 2

    monitor-enter p0

    .line 23
    :try_start_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "periods"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v0

    if-nez v0, :cond_0

    new-instance v0, Lorg/json/JSONArray;

    invoke-direct {v0}, Lorg/json/JSONArray;-><init>()V

    goto :goto_0

    :cond_0
    new-instance v1, Lorg/json/JSONArray;

    invoke-virtual {v0}, Lorg/json/JSONArray;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-direct {v1, v0}, Lorg/json/JSONArray;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    move-object v0, v1

    :goto_0
    monitor-exit p0

    return-object v0

    .line 23
    :catchall_0
    move-exception v0

    monitor-exit p0

    throw v0
.end method

.method public declared-synchronized profile(Ljava/lang/String;)Lorg/json/JSONObject;
    .locals 6

    monitor-enter p0

    .line 12
    :try_start_0
    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "profiles"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v0

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v2

    :goto_0
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v3

    if-lt v1, v3, :cond_0

    new-instance p1, Lorg/json/JSONObject;

    invoke-virtual {v2}, Lorg/json/JSONObject;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-direct {p1, v0}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-object p1

    :cond_0
    :try_start_1
    invoke-virtual {v0, v1}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "effective"

    invoke-virtual {v3, v4}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v4, p1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v4

    if-gtz v4, :cond_1

    const-string v4, "effective"

    invoke-virtual {v3, v4}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    const-string v5, "effective"

    invoke-virtual {v2, v5}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v4, v5}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    if-ltz v4, :cond_1

    move-object v2, v3

    :cond_1
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 12
    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public declared-synchronized putPeriod(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJJJJDZ)V
    .locals 20

    move-object/from16 v1, p0

    move-object/from16 v0, p1

    move-object/from16 v2, p2

    move-object/from16 v3, p3

    move-wide/from16 v4, p4

    move-wide/from16 v6, p6

    move-wide/from16 v8, p8

    move-wide/from16 v10, p10

    move-wide/from16 v12, p12

    monitor-enter p0

    .line 25
    :try_start_0
    invoke-static/range {p2 .. p2}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    invoke-static/range {p3 .. p3}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    invoke-virtual/range {p2 .. p3}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v14

    if-gtz v14, :cond_9

    const/4 v14, 0x7

    const/4 v15, 0x0

    invoke-virtual {v2, v15, v14}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v3, v15, v14}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v14

    invoke-virtual {v0, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_9

    const-wide/16 v16, 0x0

    cmp-long v0, v4, v16

    if-ltz v0, :cond_8

    cmp-long v0, v6, v16

    if-ltz v0, :cond_8

    cmp-long v0, v8, v16

    if-ltz v0, :cond_8

    cmp-long v0, v10, v16

    if-ltz v0, :cond_8

    cmp-long v0, v12, v16

    if-ltz v0, :cond_8

    invoke-static/range {p14 .. p15}, Lbr/com/corridacerta/Rota77Ledger;->validKm(D)Z

    move-result v0

    if-eqz v0, :cond_8

    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Finance;->periods()Lorg/json/JSONArray;

    move-result-object v0

    const/4 v14, -0x1

    :goto_0
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v12

    if-lt v15, v12, :cond_4

    move-object v15, v2

    move-wide/from16 v12, v16

    const/4 v10, 0x0

    :goto_1
    invoke-virtual {v15, v3}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v11

    if-lez v11, :cond_3

    if-ltz v14, :cond_0

    invoke-virtual {v0, v14}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v11

    goto :goto_2

    :cond_0
    const/4 v11, 0x0

    :goto_2
    if-eqz v11, :cond_1

    const-string v15, "start"

    invoke-virtual {v11, v15}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v2, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v15

    if-eqz v15, :cond_1

    const-string v15, "end"

    invoke-virtual {v11, v15}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v3, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v15

    if-eqz v15, :cond_1

    const-string v15, "fee_cents"

    invoke-virtual {v11, v15, v12, v13}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;J)J

    move-result-wide v12

    :cond_1
    new-instance v11, Lorg/json/JSONObject;

    invoke-direct {v11}, Lorg/json/JSONObject;-><init>()V

    const-string v15, "id"

    move-object/from16 v19, v0

    move-object/from16 v0, p1

    invoke-virtual {v11, v15, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v0

    const-string v11, "start"

    invoke-virtual {v0, v11, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "end"

    invoke-virtual {v0, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "days"

    invoke-virtual {v0, v2, v10}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "rota_cents"

    invoke-virtual {v0, v2, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "other99_cents"

    invoke-virtual {v0, v2, v6, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "other_income_cents"

    invoke-virtual {v0, v2, v8, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "income_cents"

    add-long v3, v4, v6

    add-long/2addr v3, v8

    invoke-virtual {v0, v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "fuel_cents"

    move-wide/from16 v10, p10

    invoke-virtual {v0, v2, v10, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "rent_cents"

    move-wide/from16 v5, p12

    invoke-virtual {v0, v2, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "fee_cents"

    invoke-virtual {v0, v2, v12, v13}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "extra_cents"

    const/4 v7, 0x0

    invoke-virtual {v0, v2, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "km"

    move-wide/from16 v7, p14

    invoke-virtual {v0, v2, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "estimated"

    move/from16 v7, p16

    invoke-virtual {v0, v2, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "after_fuel_cents"

    sub-long/2addr v3, v10

    invoke-virtual {v0, v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "cost_cents"

    add-long v7, v10, v5

    add-long/2addr v7, v12

    invoke-virtual {v0, v2, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "balance_cents"

    sub-long/2addr v3, v5

    sub-long/2addr v3, v12

    invoke-virtual {v0, v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "saved_at"

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v3

    invoke-virtual {v0, v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    if-ltz v14, :cond_2

    move-object/from16 v2, v19

    invoke-virtual {v2, v14, v0}, Lorg/json/JSONArray;->put(ILjava/lang/Object;)Lorg/json/JSONArray;

    goto :goto_3

    :cond_2
    move-object/from16 v2, v19

    invoke-virtual {v2, v0}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    :goto_3
    iget-object v0, v1, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v3, "periods"

    invoke-virtual {v0, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Finance;->save()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-void

    :cond_3
    move-object v4, v0

    move/from16 v18, v10

    const/4 v5, 0x0

    move-object/from16 v0, p1

    move-wide/from16 v10, p10

    :try_start_1
    invoke-virtual {v1, v15}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v5

    const-string v6, "monthly_cents"

    invoke-virtual {v5, v6}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    invoke-static {v5, v6, v15}, Lbr/com/corridacerta/Rota77Finance;->monthlyDaily(JLjava/lang/String;)J

    move-result-wide v5

    add-long/2addr v12, v5

    add-int/lit8 v5, v18, 0x1

    invoke-static {v15}, Lbr/com/corridacerta/Rota77Finance;->next(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v15

    move-wide/from16 v6, p6

    move-object v0, v4

    move v10, v5

    move-wide/from16 v4, p4

    goto/16 :goto_1

    :cond_4
    move-object v4, v0

    move-object/from16 v0, p1

    invoke-virtual {v4, v15}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v5

    const-string v6, "id"

    invoke-virtual {v5, v6}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v0, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_5

    move v14, v15

    goto :goto_5

    :cond_5
    const-string v6, "end"

    invoke-virtual {v5, v6}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v2, v6}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v6

    if-gtz v6, :cond_7

    const-string v6, "start"

    invoke-virtual {v5, v6}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3, v5}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v5

    if-gez v5, :cond_6

    goto :goto_5

    :cond_6
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v2, "Estas datas j\u00e1 est\u00e3o em outro per\u00edodo. Edite o existente para n\u00e3o duplicar."

    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    :goto_4
    throw v0

    :cond_7
    :goto_5
    add-int/lit8 v15, v15, 0x1

    move-wide/from16 v6, p6

    move-wide/from16 v12, p12

    move-object v0, v4

    move-wide/from16 v4, p4

    goto/16 :goto_0

    :cond_8
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v2, "Confere os valores"

    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    goto :goto_4

    :cond_9
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v2, "Use datas em ordem e dentro do mesmo m\u00eas"

    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    goto :goto_4

    .line 25
    :catchall_0
    move-exception v0

    monitor-exit p0

    throw v0
.end method

.method public declared-synchronized record(Ljava/lang/String;JJJDJ)V
    .locals 4

    monitor-enter p0

    .line 15
    :try_start_0
    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-nez v0, :cond_4

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "start_day"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-ltz v0, :cond_3

    const-wide/16 v0, 0x0

    cmp-long v2, p2, v0

    if-ltz v2, :cond_2

    cmp-long v2, p4, v0

    if-ltz v2, :cond_2

    cmp-long v2, p6, v0

    if-ltz v2, :cond_2

    cmp-long v0, p10, v0

    if-ltz v0, :cond_2

    invoke-static {p8, p9}, Lbr/com/corridacerta/Rota77Ledger;->validKm(D)Z

    move-result v0

    if-eqz v0, :cond_2

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "days"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    invoke-virtual {v0, p1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-eqz v0, :cond_0

    const-string v1, "costs"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_0

    const-string v1, "costs"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    goto :goto_0

    :cond_0
    invoke-virtual {p0, p1}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    :goto_0
    iget-object v1, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "odometers"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v1

    if-eqz v1, :cond_1

    invoke-virtual {v1, p1}, Lorg/json/JSONObject;->remove(Ljava/lang/String;)Ljava/lang/Object;

    :cond_1
    iget-object v1, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "days"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v1

    new-instance v2, Lorg/json/JSONObject;

    invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V

    const-string v3, "rota_cents"

    invoke-virtual {v2, v3, p2, p3}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "other99_cents"

    invoke-virtual {p2, p3, p4, p5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "other_income_cents"

    invoke-virtual {p2, p3, p6, p7}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "km"

    invoke-virtual {p2, p3, p8, p9}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "extra_cents"

    invoke-virtual {p2, p3, p10, p11}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "costs"

    invoke-virtual {p2, p3, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p2

    const-string p3, "saved_at"

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide p4

    invoke-virtual {p2, p3, p4, p5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p2

    invoke-virtual {v1, p1, p2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Finance;->save()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-void

    :cond_2
    :try_start_1
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string p2, "Valores n\u00e3o podem ser negativos"

    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    :goto_1
    throw p1

    :cond_3
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string p2, "Ajusta a data de in\u00edcio do aluguel para incluir esse dia"

    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    goto :goto_1

    :cond_4
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string p2, "Esse dia j\u00e1 est\u00e1 no fechamento por per\u00edodo. Edite o per\u00edodo."

    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    goto :goto_1

    .line 15
    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public declared-synchronized removePeriod(Ljava/lang/String;)V
    .locals 5

    monitor-enter p0

    .line 26
    :try_start_0
    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Finance;->periods()Lorg/json/JSONArray;

    move-result-object v0

    new-instance v1, Lorg/json/JSONArray;

    invoke-direct {v1}, Lorg/json/JSONArray;-><init>()V

    const/4 v2, 0x0

    :goto_0
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v3

    if-lt v2, v3, :cond_0

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v0, "periods"

    invoke-virtual {p1, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Finance;->save()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-void

    :cond_0
    :try_start_1
    invoke-virtual {v0, v2}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "id"

    invoke-virtual {v3, v4}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {p1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1

    invoke-virtual {v0, v2}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    invoke-virtual {v1, v3}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    :cond_1
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 26
    :catchall_0
    move-exception p1

    monitor-exit p0

    throw p1
.end method

.method public declared-synchronized snapshot()Lorg/json/JSONObject;
    .locals 2

    monitor-enter p0

    .line 11
    :try_start_0
    new-instance v0, Lorg/json/JSONObject;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    invoke-virtual {v1}, Lorg/json/JSONObject;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    monitor-exit p0

    return-object v0

    .line 11
    :catchall_0
    move-exception v0

    monitor-exit p0

    throw v0
.end method

.method public declared-synchronized importEricNovember13()V
    .locals 28

    move-object/from16 v15, p0

    monitor-enter p0

    .line 28
    :try_start_0
    iget-object v0, v15, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "import_eric_report_20261113"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    if-eqz v0, :cond_0

    monitor-exit p0

    return-void

    .line 29
    :cond_0
    :try_start_1
    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Finance;->periods()Lorg/json/JSONArray;

    move-result-object v0

    const-wide/16 v1, 0x0

    const/4 v14, 0x0

    move-wide v4, v1

    move v3, v14

    :goto_0
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v6

    if-lt v3, v6, :cond_10

    .line 30
    const-string v3, "2026-11-05"

    :goto_1
    const-string v6, "2026-11-12"

    invoke-virtual {v3, v6}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v6

    if-lez v6, :cond_e

    .line 31
    iget-object v3, v15, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-virtual {v3}, Ljava/io/File;->getParentFile()Ljava/io/File;

    move-result-object v3

    invoke-static {v3}, Lbr/com/corridacerta/Receipt99;->completedSnapshot(Ljava/io/File;)Lorg/json/JSONObject;

    move-result-object v3

    const-string v6, "uber_totals"

    invoke-virtual {v3, v6}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v3

    if-eqz v3, :cond_3

    const-string v6, "2026-11-05"

    :goto_2
    const-string v7, "2026-11-12"

    invoke-virtual {v6, v7}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v7

    if-lez v7, :cond_1

    goto :goto_3

    :cond_1
    invoke-virtual {v3, v6}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v7

    if-eqz v7, :cond_2

    const-string v8, "cents"

    invoke-virtual {v7, v8}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    add-long/2addr v1, v7

    :cond_2
    invoke-static {v6}, Lbr/com/corridacerta/Rota77Finance;->next(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    goto :goto_2

    :cond_3
    :goto_3
    move-wide v12, v1

    add-long/2addr v4, v12

    iget-object v1, v15, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "report_preserved_other_cents"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_4

    iget-object v1, v15, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "report_preserved_other_cents"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    move-wide/from16 v18, v1

    goto :goto_4

    :cond_4
    iget-object v1, v15, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "report_preserved_other_cents"

    invoke-virtual {v1, v2, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    move-wide/from16 v18, v4

    .line 32
    :goto_4
    :try_start_2
    new-instance v1, Ljava/io/File;

    iget-object v2, v15, Lbr/com/corridacerta/Rota77Finance;->file:Ljava/io/File;

    invoke-virtual {v2}, Ljava/io/File;->getParentFile()Ljava/io/File;

    move-result-object v2

    const-string v3, "finance_before_report_20261113.json"

    invoke-direct {v1, v2, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    move-result v2

    if-nez v2, :cond_5

    invoke-virtual {v1}, Ljava/io/File;->toPath()Ljava/nio/file/Path;

    move-result-object v1

    iget-object v2, v15, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    invoke-virtual {v2}, Lorg/json/JSONObject;->toString()Ljava/lang/String;

    move-result-object v2

    sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {v2, v3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v2

    new-array v3, v14, [Ljava/nio/file/OpenOption;

    invoke-static {v1, v2, v3}, Ljava/nio/file/Files;->write(Ljava/nio/file/Path;[B[Ljava/nio/file/OpenOption;)Ljava/nio/file/Path;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 33
    :cond_5
    :try_start_3
    new-instance v1, Lorg/json/JSONArray;

    invoke-direct {v1}, Lorg/json/JSONArray;-><init>()V

    move v2, v14

    :goto_5
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v3

    if-lt v2, v3, :cond_b

    iget-object v0, v15, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "periods"

    invoke-virtual {v0, v2, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 34
    const-string v0, "2026-11-09"

    invoke-virtual {v15, v0}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "2026-11-13"

    invoke-virtual {v15, v1}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v10

    iget-object v1, v15, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "start_day"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    const-string v2, "2026-11-09"

    invoke-virtual {v1, v2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v1

    if-lez v1, :cond_6

    const-string v1, "2026-11-09"

    :goto_6
    move-object/from16 v16, v1

    goto :goto_7

    :cond_6
    iget-object v1, v15, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "start_day"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    goto :goto_6

    .line 35
    :goto_7
    const-string v2, "2026-11-09"

    const-string v1, "tank_cents"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v6

    const-string v1, "tank_litres"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v8

    const-string v1, "tank_km"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v20

    const-string v1, "monthly_cents"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v22

    const-wide/32 v4, 0x18e70

    move-object/from16 v1, p0

    move-object/from16 v3, v16

    move-object v0, v10

    move-wide/from16 v10, v20

    move-wide/from16 v24, v12

    move-wide/from16 v12, v22

    invoke-virtual/range {v1 .. v13}, Lbr/com/corridacerta/Rota77Finance;->configure(Ljava/lang/String;Ljava/lang/String;JJDDJ)V

    .line 36
    const-string v2, "2026-11-13"

    const-string v1, "monthly_cents"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    const-wide/32 v4, 0x18e70

    const-wide/16 v6, 0x558c

    const-wide/high16 v8, 0x4042000000000000L    # 36.0

    const-wide v10, 0x407b300000000000L    # 435.0

    move-object/from16 v1, p0

    move-object/from16 v3, v16

    invoke-virtual/range {v1 .. v13}, Lbr/com/corridacerta/Rota77Finance;->configure(Ljava/lang/String;Ljava/lang/String;JJDDJ)V

    .line 37
    const-string v0, "2026-11-09"

    :goto_8
    const-string v1, "2026-11-15"

    invoke-virtual {v0, v1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v1

    const v9, 0x18e70

    if-lez v1, :cond_9

    .line 38
    const-wide v0, 0x40ec75b6db6db6dbL    # 58285.71428571428

    invoke-static {v0, v1}, Ljava/lang/Math;->round(D)J

    move-result-wide v3

    const-string v2, "eric-confirmed-20261112"

    const-string v0, "2026-11-05"

    const-string v10, "2026-11-12"
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    const-wide/32 v5, 0xd6d8

    add-long/2addr v5, v3

    move/from16 v20, v14

    move-wide v13, v5

    const-wide v5, 0x409b300000000000L    # 1740.0

    move-object v1, v15

    move-wide v15, v5

    const/16 v17, 0x1

    const-wide/32 v5, 0x12bbf

    const-wide/32 v7, 0x2667f

    const-wide/32 v11, 0x15630

    move-object/from16 v1, p0

    move-wide/from16 v26, v3

    move-object v3, v0

    move-object v4, v10

    move v0, v9

    move-wide/from16 v9, v18

    :try_start_4
    invoke-virtual/range {v1 .. v17}, Lbr/com/corridacerta/Rota77Finance;->putPeriod(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJJJJDZ)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 39
    move-object/from16 v6, p0

    :try_start_5
    iget-object v1, v6, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v2, "periods"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v1

    move/from16 v14, v20

    :goto_9
    invoke-virtual {v1}, Lorg/json/JSONArray;->length()I

    move-result v2

    if-lt v14, v2, :cond_7

    .line 40
    iget-object v0, v6, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "import_eric_report_20261113"

    const/4 v2, 0x1

    invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Finance;->save()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    monitor-exit p0

    return-void

    .line 39
    :cond_7
    :try_start_6
    invoke-virtual {v1, v14}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "eric-confirmed-20261112"

    const-string v4, "id"

    invoke-virtual {v2, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_8

    const-string v3, "reported99_rides"

    const/16 v4, 0x7a

    invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "reported_rota_rides"

    const/16 v4, 0x34

    invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "uber_cents"

    move-wide/from16 v4, v24

    invoke-virtual {v2, v3, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "odometer_start"

    const/16 v7, 0x24ea

    invoke-virtual {v2, v3, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "odometer_end"

    const/16 v7, 0x2bb6

    invoke-virtual {v2, v3, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "fuel_tanks"

    const/4 v7, 0x4

    invoke-virtual {v2, v3, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "tank_reference_cents"

    const/16 v7, 0x558c

    invoke-virtual {v2, v3, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "rent_first_cents"

    const v7, 0xd6d8

    invoke-virtual {v2, v3, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "rent_week_cents"

    invoke-virtual {v2, v3, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "rent_accrued_current_cents"

    move-wide/from16 v7, v26

    invoke-virtual {v2, v3, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "rent_remaining_cents"

    const-wide/32 v9, 0x18e70

    sub-long/2addr v9, v7

    invoke-virtual {v2, v3, v9, v10}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "report_rota99_cents"

    const v9, 0x3923e

    invoke-virtual {v2, v3, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "source"

    const-string v9, "Prints mensais at\u00e9 12/11, od\u00f4metro e aluguel informados pelo motorista"

    invoke-virtual {v2, v3, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "note"

    const-string v9, "Gasolina estimada em 4 \u00d7 R$219. Primeira semana 05\u201308/11 conforme fechamento anterior; atual 09\u201315/11. Outras receitas antigas preservadas separadamente."

    invoke-virtual {v2, v3, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    goto :goto_a

    :cond_8
    move-wide/from16 v4, v24

    move-wide/from16 v7, v26

    :goto_a
    add-int/lit8 v14, v14, 0x1

    move-wide/from16 v24, v4

    move-wide/from16 v26, v7

    goto/16 :goto_9

    .line 27
    :catchall_0
    move-exception v0

    move-object/from16 v6, p0

    goto/16 :goto_d

    .line 37
    :cond_9
    move v1, v9

    move/from16 v20, v14

    move-object v6, v15

    move-wide/from16 v4, v24

    iget-object v2, v6, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v3, "days"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v2

    invoke-virtual {v2, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v2

    if-eqz v2, :cond_a

    const-string v3, "costs"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v3

    if-eqz v3, :cond_a

    const-string v3, "costs"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "weekly_cents"

    invoke-virtual {v2, v3, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    :cond_a
    invoke-static {v0}, Lbr/com/corridacerta/Rota77Finance;->next(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    move-wide/from16 v24, v4

    move-object v15, v6

    move/from16 v14, v20

    goto/16 :goto_8

    .line 33
    :cond_b
    move-wide v4, v12

    move/from16 v20, v14

    move-object v6, v15

    invoke-virtual {v0, v2}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    const-string v7, "end"

    invoke-virtual {v3, v7}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v7

    const-string v8, "2026-11-05"

    invoke-virtual {v7, v8}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v7

    if-ltz v7, :cond_c

    const-string v7, "start"

    invoke-virtual {v3, v7}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v7

    const-string v8, "2026-11-12"

    invoke-virtual {v7, v8}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v7

    if-lez v7, :cond_d

    :cond_c
    invoke-virtual {v1, v3}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    :cond_d
    add-int/lit8 v2, v2, 0x1

    move-wide v12, v4

    move-object v15, v6

    move/from16 v14, v20

    goto/16 :goto_5

    .line 32
    :catch_0
    move-exception v0

    move-object v6, v15

    new-instance v1, Ljava/lang/IllegalStateException;

    const-string v2, "N\u00e3o foi poss\u00edvel preservar o financeiro anterior."

    invoke-direct {v1, v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    throw v1

    .line 30
    :cond_e
    move/from16 v20, v14

    move-object v6, v15

    invoke-virtual {v6, v3}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v7

    if-nez v7, :cond_f

    invoke-virtual {v6, v3}, Lbr/com/corridacerta/Rota77Finance;->entry(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v7

    const-string v8, "other_income_cents"

    invoke-virtual {v7, v8}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    add-long/2addr v4, v7

    :cond_f
    invoke-static {v3}, Lbr/com/corridacerta/Rota77Finance;->next(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    move-object v15, v6

    move/from16 v14, v20

    goto/16 :goto_1

    .line 29
    :cond_10
    move/from16 v20, v14

    move-object v6, v15

    invoke-virtual {v0, v3}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v7

    const-string v8, "start"

    invoke-virtual {v7, v8}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v8

    const-string v9, "2026-11-12"

    invoke-virtual {v8, v9}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v8

    if-gtz v8, :cond_13

    const-string v8, "end"

    invoke-virtual {v7, v8}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v8

    const-string v9, "2026-11-05"

    invoke-virtual {v8, v9}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v8

    if-ltz v8, :cond_13

    const-string v8, "start"

    invoke-virtual {v7, v8}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v8

    const-string v9, "2026-11-05"

    invoke-virtual {v8, v9}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v8

    if-ltz v8, :cond_12

    const-string v8, "end"

    invoke-virtual {v7, v8}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v8

    const-string v9, "2026-11-12"

    invoke-virtual {v8, v9}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v8

    if-lez v8, :cond_11

    goto :goto_b

    :cond_11
    const-string v8, "other_income_cents"

    invoke-virtual {v7, v8}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    add-long/2addr v4, v7

    goto :goto_c

    :cond_12
    :goto_b
    iget-object v0, v6, Lbr/com/corridacerta/Rota77Finance;->data:Lorg/json/JSONObject;

    const-string v1, "report_import_note"

    const-string v2, "Fechamento existente cruza 05\u201312/11; confira antes de consolidar."

    invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Finance;->save()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    monitor-exit p0

    return-void

    :cond_13
    :goto_c
    add-int/lit8 v3, v3, 0x1

    move-object v15, v6

    move/from16 v14, v20

    goto/16 :goto_0

    .line 27
    :catchall_1
    move-exception v0

    goto :goto_d

    :catchall_2
    move-exception v0

    move-object v6, v15

    :goto_d
    monitor-exit p0

    throw v0
.end method
