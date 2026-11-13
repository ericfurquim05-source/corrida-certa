.class public final Lbr/com/corridacerta/FareColors;
.super Ljava/lang/Object;
.source "FareColors.java"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static background(Lbr/com/corridacerta/core/Offer;)I
    .locals 0

    .line 9
    invoke-static {p0}, Lbr/com/corridacerta/FareColors;->band(Lbr/com/corridacerta/core/Offer;)I

    move-result p0

    invoke-static {p0}, Lbr/com/corridacerta/FareColors;->color(I)I

    move-result p0

    return p0
.end method

.method public static band(DZ)I
    .locals 2

    .line 5
    if-nez p2, :cond_4

    invoke-static {p0, p1}, Ljava/lang/Double;->isFinite(D)Z

    move-result p2

    if-eqz p2, :cond_4

    const-wide/16 v0, 0x0

    cmpg-double p2, p0, v0

    if-gez p2, :cond_0

    goto :goto_0

    :cond_0
    const-wide v0, 0x3fffffffffbb47d0L    # 1.999999999

    cmpl-double p2, p0, v0

    if-ltz p2, :cond_1

    const/4 p0, 0x3

    return p0

    :cond_1
    const-wide v0, 0x3ffe66666621ae36L    # 1.8999999989999998

    cmpl-double p2, p0, v0

    if-ltz p2, :cond_2

    const/4 p0, 0x2

    return p0

    :cond_2
    const-wide v0, 0x3ff7ffffffbb47d0L    # 1.499999999

    cmpl-double p0, p0, v0

    if-ltz p0, :cond_3

    const/4 p0, 0x1

    return p0

    :cond_3
    const/4 p0, 0x0

    return p0

    :cond_4
    :goto_0
    const/4 p0, -0x1

    return p0
.end method

.method public static band(Lbr/com/corridacerta/core/Offer;)I
    .locals 2

    .line 7
    invoke-static {p0}, Lbr/com/corridacerta/FareColors;->rate(Lbr/com/corridacerta/core/Offer;)D

    move-result-wide v0

    iget-boolean p0, p0, Lbr/com/corridacerta/core/Offer;->partial:Z

    invoke-static {v0, v1, p0}, Lbr/com/corridacerta/FareColors;->band(DZ)I

    move-result p0

    return p0
.end method

.method public static color(I)I
    .locals 0

    .line 8
    packed-switch p0, :pswitch_data_0

    const p0, -0x9b8b75

    return p0

    :pswitch_0
    const p0, -0xea9a40

    return p0

    :pswitch_1
    const p0, -0xea7fc3

    return p0

    :pswitch_2
    const p0, -0x440dc

    return p0

    :pswitch_3
    const p0, -0x23d9da

    return p0

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static foreground(Lbr/com/corridacerta/core/Offer;)I
    .locals 1

    .line 10
    invoke-static {p0}, Lbr/com/corridacerta/FareColors;->band(Lbr/com/corridacerta/core/Offer;)I

    move-result p0

    const/4 v0, 0x1

    if-ne p0, v0, :cond_0

    const p0, -0xe8d1ca

    goto :goto_0

    :cond_0
    const/4 p0, -0x1

    :goto_0
    return p0
.end method

.method public static label(Lbr/com/corridacerta/core/Offer;)Ljava/lang/String;
    .locals 0

    .line 11
    invoke-static {p0}, Lbr/com/corridacerta/FareColors;->band(Lbr/com/corridacerta/core/Offer;)I

    move-result p0

    packed-switch p0, :pswitch_data_0

    const-string p0, "LEITURA INCOMPLETA"

    return-object p0

    :pswitch_0
    const-string p0, "\u00d3TIMA TARIFA"

    return-object p0

    :pswitch_1
    const-string p0, "BOA TARIFA"

    return-object p0

    :pswitch_2
    const-string p0, "ANALISA"

    return-object p0

    :pswitch_3
    const-string p0, "TARIFA BAIXA"

    return-object p0

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static rate(Lbr/com/corridacerta/core/Offer;)D
    .locals 4

    .line 6
    invoke-virtual {p0}, Lbr/com/corridacerta/core/Offer;->totalKm()D

    move-result-wide v0

    const-wide/16 v2, 0x0

    cmpl-double v2, v0, v2

    if-lez v2, :cond_0

    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->price:D

    invoke-static {v2, v3}, Ljava/lang/Double;->isFinite(D)Z

    move-result v2

    if-eqz v2, :cond_0

    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->price:D

    div-double/2addr v2, v0

    goto :goto_0

    :cond_0
    const-wide/high16 v2, 0x7ff8000000000000L    # Double.NaN

    :goto_0
    return-wide v2
.end method
