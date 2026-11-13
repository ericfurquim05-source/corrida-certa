.class public final Lbr/com/corridacerta/core/Analyzer;
.super Ljava/lang/Object;
.source "Analyzer.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lbr/com/corridacerta/core/Analyzer$Result;,
        Lbr/com/corridacerta/core/Analyzer$Rules;
    }
.end annotation


# static fields
.field public static final GREEN:I = 0x2

.field public static final RED:I = 0x0

.field public static final UNKNOWN:I = -0x1

.field public static final YELLOW:I = 0x1


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;
    .locals 13

    .line 43
    new-instance v0, Lbr/com/corridacerta/core/Analyzer$Result;

    invoke-direct {v0}, Lbr/com/corridacerta/core/Analyzer$Result;-><init>()V

    .line 44
    invoke-virtual {p0}, Lbr/com/corridacerta/core/Offer;->totalKm()D

    move-result-wide v1

    invoke-virtual {p0}, Lbr/com/corridacerta/core/Offer;->totalMin()D

    move-result-wide v3

    const-wide/16 v5, 0x0

    cmpl-double v7, v1, v5

    const-wide/high16 v8, 0x7ff8000000000000L    # Double.NaN

    if-lez v7, :cond_0

    .line 45
    iget-wide v10, p0, Lbr/com/corridacerta/core/Offer;->price:D

    div-double/2addr v10, v1

    goto :goto_0

    :cond_0
    move-wide v10, v8

    :goto_0
    iput-wide v10, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    cmpl-double v7, v3, v5

    if-lez v7, :cond_1

    .line 46
    iget-wide v7, p0, Lbr/com/corridacerta/core/Offer;->price:D

    const-wide/high16 v9, 0x404e000000000000L    # 60.0

    div-double/2addr v3, v9

    div-double v8, v7, v3

    :cond_1
    iput-wide v8, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsHour:D

    .line 47
    iget-wide v3, p0, Lbr/com/corridacerta/core/Offer;->price:D

    iget-wide v7, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    mul-double/2addr v7, v1

    sub-double/2addr v3, v7

    iput-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Result;->profit:D

    .line 48
    iget-wide v1, p0, Lbr/com/corridacerta/core/Offer;->price:D

    cmpl-double v1, v1, v5

    if-lez v1, :cond_2

    iget-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->profit:D

    iget-wide v3, p0, Lbr/com/corridacerta/core/Offer;->price:D

    div-double/2addr v1, v3

    goto :goto_1

    :cond_2
    move-wide v1, v5

    :goto_1
    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->profitPct:D

    .line 51
    iget-wide v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    .line 52
    iget-wide v3, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRidePrice:D

    cmpl-double v3, v3, v5

    if-lez v3, :cond_3

    iget-wide v3, p0, Lbr/com/corridacerta/core/Offer;->price:D

    iget-wide v7, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRidePrice:D

    cmpl-double v3, v3, v7

    if-ltz v3, :cond_3

    iget-boolean v3, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->overFranchise:Z

    if-nez v3, :cond_3

    iget-wide v3, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRideMinKm:D

    invoke-static {v1, v2, v3, v4}, Ljava/lang/Math;->min(DD)D

    move-result-wide v1

    :cond_3
    move-wide v11, v1

    .line 53
    iget-wide v7, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    iget-wide v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    invoke-static {v1, v2, v11, v12}, Ljava/lang/Math;->max(DD)D

    move-result-wide v9

    invoke-static/range {v7 .. v12}, Lbr/com/corridacerta/core/Analyzer;->level(DDD)I

    move-result v1

    iput v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelKm:I

    .line 54
    iget-wide v7, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsHour:D

    iget-wide v9, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    iget-wide v11, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    invoke-static/range {v7 .. v12}, Lbr/com/corridacerta/core/Analyzer;->level(DDD)I

    move-result v1

    iput v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelHour:I

    .line 55
    iget-wide v7, p0, Lbr/com/corridacerta/core/Offer;->rating:D

    iget-wide v9, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingGreen:D

    iget-wide v11, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingYellow:D

    invoke-static/range {v7 .. v12}, Lbr/com/corridacerta/core/Analyzer;->level(DDD)I

    move-result v1

    iput v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelRating:I

    .line 58
    iget v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelKm:I

    const/4 v2, 0x2

    invoke-static {v2, v1}, Lbr/com/corridacerta/core/Analyzer;->worst(II)I

    move-result v1

    .line 59
    iget v3, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelHour:I

    invoke-static {v1, v3}, Lbr/com/corridacerta/core/Analyzer;->worst(II)I

    move-result v1

    .line 60
    iget v3, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelRating:I

    invoke-static {v1, v3}, Lbr/com/corridacerta/core/Analyzer;->worst(II)I

    move-result v1

    .line 61
    iget v3, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelKm:I

    if-nez v3, :cond_4

    iget-object v3, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v4, "R$/km baixo"

    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 62
    :cond_4
    iget v3, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelHour:I

    if-nez v3, :cond_5

    iget-object v3, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v4, "R$/hora baixo"

    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 63
    :cond_5
    iget v3, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelRating:I

    if-nez v3, :cond_6

    iget-object v3, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v4, "Nota baixa"

    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 65
    :cond_6
    iget-wide v3, p0, Lbr/com/corridacerta/core/Offer;->price:D

    iget-wide v7, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->minPrice:D

    cmpg-double v3, v3, v7

    const/4 v4, 0x0

    if-gez v3, :cond_7

    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v3, "Abaixo do valor m\u00ednimo"

    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :goto_2
    move v1, v4

    goto :goto_3

    .line 66
    :cond_7
    iget-wide v7, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRidePrice:D

    cmpl-double v3, v7, v5

    if-lez v3, :cond_8

    iget-wide v7, p0, Lbr/com/corridacerta/core/Offer;->price:D

    iget-wide v9, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRidePrice:D

    cmpg-double v3, v7, v9

    if-gez v3, :cond_8

    iget-wide v7, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    invoke-static {v7, v8}, Ljava/lang/Double;->isNaN(D)Z

    move-result v3

    if-nez v3, :cond_8

    iget-wide v7, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    iget-wide v9, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRideMinKm:D

    cmpg-double v3, v7, v9

    if-gez v3, :cond_8

    .line 68
    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v7, "Corrida pequena abaixo de R$ "

    invoke-direct {v3, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v7, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRideMinKm:D

    invoke-static {v7, v8, v2}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v7, "/km"

    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_2

    .line 70
    :cond_8
    :goto_3
    iget-wide v7, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->maxPickupKm:D

    cmpl-double v3, v7, v5

    if-lez v3, :cond_9

    iget-wide v7, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    iget-wide v9, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->maxPickupKm:D

    cmpl-double v3, v7, v9

    if-lez v3, :cond_9

    .line 71
    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    sget-object v3, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    iget-wide v7, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    invoke-static {v7, v8}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v7

    filled-new-array {v7}, [Ljava/lang/Object;

    move-result-object v7

    const-string v8, "Busca longe (%.1f km)"

    invoke-static {v3, v8, v7}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    const/16 v7, 0x2e

    const/16 v8, 0x2c

    invoke-virtual {v3, v7, v8}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object v3

    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_4

    :cond_9
    move v4, v1

    .line 73
    :goto_4
    iget-wide v7, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->maxTripKm:D

    cmpl-double v1, v7, v5

    const/4 v3, 0x1

    if-lez v1, :cond_a

    iget-wide v5, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    iget-wide v7, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->maxTripKm:D

    cmpl-double v1, v5, v7

    if-lez v1, :cond_a

    invoke-static {v4, v3}, Lbr/com/corridacerta/core/Analyzer;->worst(II)I

    move-result v4

    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v5, "Viagem longa"

    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 74
    :cond_a
    iget-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->hasStop:Z

    if-eqz v1, :cond_c

    iget-boolean v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->stopIsYellow:Z

    if-eqz v1, :cond_b

    invoke-static {v4, v3}, Lbr/com/corridacerta/core/Analyzer;->worst(II)I

    move-result v4

    :cond_b
    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v5, "Tem parada"

    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 75
    :cond_c
    iget-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->newPassenger:Z

    if-eqz v1, :cond_e

    iget-boolean v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->newPaxIsYellow:Z

    if-eqz v1, :cond_d

    invoke-static {v4, v3}, Lbr/com/corridacerta/core/Analyzer;->worst(II)I

    move-result v4

    :cond_d
    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v5, "Passageiro novo"

    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 76
    :cond_e
    iget-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->cash:Z

    if-eqz v1, :cond_10

    iget-boolean v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->cashIsYellow:Z

    if-eqz v1, :cond_f

    invoke-static {v4, v3}, Lbr/com/corridacerta/core/Analyzer;->worst(II)I

    move-result v4

    :cond_f
    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v5, "Pagamento em dinheiro"

    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 77
    :cond_10
    iget-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->marketPickup:Z

    if-eqz v1, :cond_11

    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v5, "Embarque em mercado"

    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 78
    :cond_11
    iget-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->partial:Z

    if-eqz v1, :cond_12

    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v5, "Leitura incompleta (sem a busca): confira"

    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 79
    :cond_12
    iget-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->kmCorrected:Z

    if-eqz v1, :cond_13

    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v5, "km conferidos pelo R$/km do app"

    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 80
    :cond_13
    iget-boolean v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->overFranchise:Z

    if-eqz v1, :cond_14

    iget-object v1, v0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    const-string v5, "Passou da franquia de km"

    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 81
    :cond_14
    iget-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->partial:Z

    if-eqz v1, :cond_15

    if-ne v4, v2, :cond_15

    move v4, v3

    .line 82
    :cond_15
    const-string v1, "rota77"
    iget-object v5, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;
    invoke-virtual {v1, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :rota_keep_verdict
    iget-wide v5, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D
    invoke-static {v5, v6}, Lbr/com/corridacerta/Rota77Policy;->alwaysGreen(D)Z
    move-result v1
    if-eqz v1, :rota_keep_verdict
    const/4 v4, 0x2
    iput v4, v0, Lbr/com/corridacerta/core/Analyzer$Result;->levelKm:I
    :rota_keep_verdict
    const-string v1, "99"
    iget-object v5, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;
    invoke-virtual {v1, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v11
    iget-boolean v12, p0, Lbr/com/corridacerta/core/Offer;->partial:Z
    iget-wide v5, p0, Lbr/com/corridacerta/core/Offer;->pickupMin:D
    const-wide/16 v7, 0x0
    cmpl-double v1, v5, v7
    if-gtz v1, :known_pickup_time48
    const-wide/high16 v5, 0x7ff8000000000000L
    iput-wide v5, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsHour:D
    :known_pickup_time48
    iget-boolean p1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->binary:Z

    if-eqz p1, :cond_16

    if-ne v4, v3, :cond_16

    iget-boolean p0, p0, Lbr/com/corridacerta/core/Offer;->partial:Z

    if-nez p0, :cond_16

    goto :goto_5

    :cond_16
    move v2, v4

    .line 83
    :goto_5
    if-eqz v12, :complete_route_48
    const/4 v2, -0x1
    const-wide/high16 v5, 0x7ff8000000000000L
    iput-wide v5, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D
    iput-wide v5, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsHour:D
    :complete_route_48
    if-eqz v11, :keep_flag49
    iget-wide v5, v0, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D
    invoke-static {v5, v6, v12, v2}, Lbr/com/corridacerta/Negocia99Policy;->flag(DZI)I
    move-result v2
    :keep_flag49
    iput v2, v0, Lbr/com/corridacerta/core/Analyzer$Result;->verdict:I
    return-object v0
.end method

.method public static dec(DI)Ljava/lang/String;
    .locals 3

    .line 106
    invoke-static {p0, p1}, Ljava/lang/Double;->isNaN(D)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string p0, "\u2013"

    return-object p0

    .line 107
    :cond_0
    const-string v0, "pt-BR"

    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "%."

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p2

    const-string v1, "f"

    invoke-virtual {p2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    filled-new-array {p0}, [Ljava/lang/Object;

    move-result-object p0

    invoke-static {v0, p2, p0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static duration(D)Ljava/lang/String;
    .locals 2

    .line 111
    invoke-static {p0, p1}, Ljava/lang/Math;->round(D)J

    move-result-wide p0

    long-to-int p0, p0

    const/16 p1, 0x3c

    if-ge p0, p1, :cond_0

    .line 112
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p0

    const-string p1, " min"

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0

    .line 113
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    div-int/lit8 v1, p0, 0x3c

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "h"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    rem-int/2addr p0, p1

    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p0

    filled-new-array {p0}, [Ljava/lang/Object;

    move-result-object p0

    const-string p1, "%02d"

    invoke-static {v1, p1, p0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    const-string p1, "m"

    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static level(DDD)I
    .locals 1

    .line 88
    invoke-static {p0, p1}, Ljava/lang/Double;->isNaN(D)Z

    move-result v0

    if-eqz v0, :cond_0

    const/4 p0, -0x1

    return p0

    :cond_0
    cmpl-double p2, p0, p2

    if-ltz p2, :cond_1

    const/4 p0, 0x2

    return p0

    :cond_1
    cmpl-double p0, p0, p4

    if-ltz p0, :cond_2

    const/4 p0, 0x1

    return p0

    :cond_2
    const/4 p0, 0x0

    return p0
.end method

.method public static money(D)Ljava/lang/String;
    .locals 1

    .line 101
    invoke-static {p0, p1}, Ljava/lang/Double;->isNaN(D)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string p0, "\u2013"

    return-object p0

    .line 102
    :cond_0
    const-string v0, "pt-BR"

    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v0

    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    filled-new-array {p0}, [Ljava/lang/Object;

    move-result-object p0

    const-string p1, "%,.2f"

    invoke-static {v0, p1, p0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private static worst(II)I
    .locals 1

    const/4 v0, -0x1

    if-ne p1, v0, :cond_0

    return p0

    .line 96
    :cond_0
    invoke-static {p0, p1}, Ljava/lang/Math;->min(II)I

    move-result p0

    return p0
.end method
