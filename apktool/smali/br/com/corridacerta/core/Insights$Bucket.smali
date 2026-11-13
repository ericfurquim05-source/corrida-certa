.class public final Lbr/com/corridacerta/core/Insights$Bucket;
.super Ljava/lang/Object;
.source "Insights.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbr/com/corridacerta/core/Insights;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x19
    name = "Bucket"
.end annotation


# instance fields
.field public accepted:I

.field public acceptedPrice:D

.field public green:I

.field public km:D

.field public min:D

.field public n:I

.field public price:D

.field public red:I

.field public yellow:I


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method add(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V
    .locals 6

    .line 24
    iget v0, p0, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    const/4 v1, 0x1

    add-int/2addr v0, v1

    iput v0, p0, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    .line 25
    iget-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->price:D

    iget-wide v4, p1, Lbr/com/corridacerta/core/Offer;->price:D

    add-double/2addr v2, v4

    iput-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->price:D

    .line 26
    iget-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->km:D

    invoke-virtual {p1}, Lbr/com/corridacerta/core/Offer;->totalKm()D

    move-result-wide v4

    add-double/2addr v2, v4

    iput-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->km:D

    .line 27
    iget-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->min:D

    invoke-virtual {p1}, Lbr/com/corridacerta/core/Offer;->totalMin()D

    move-result-wide v4

    add-double/2addr v2, v4

    iput-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->min:D

    .line 28
    iget-boolean v0, p1, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-eqz v0, :cond_0

    iget v0, p0, Lbr/com/corridacerta/core/Insights$Bucket;->accepted:I

    add-int/2addr v0, v1

    iput v0, p0, Lbr/com/corridacerta/core/Insights$Bucket;->accepted:I

    iget-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->acceptedPrice:D

    iget-wide v4, p1, Lbr/com/corridacerta/core/Offer;->price:D

    add-double/2addr v2, v4

    iput-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->acceptedPrice:D

    .line 29
    :cond_0
    iget p1, p2, Lbr/com/corridacerta/core/Analyzer$Result;->verdict:I

    const/4 v0, 0x2

    if-ne p1, v0, :cond_1

    iget p1, p0, Lbr/com/corridacerta/core/Insights$Bucket;->green:I

    add-int/2addr p1, v1

    iput p1, p0, Lbr/com/corridacerta/core/Insights$Bucket;->green:I

    goto :goto_0

    .line 30
    :cond_1
    iget p1, p2, Lbr/com/corridacerta/core/Analyzer$Result;->verdict:I

    if-ne p1, v1, :cond_2

    iget p1, p0, Lbr/com/corridacerta/core/Insights$Bucket;->yellow:I

    add-int/2addr p1, v1

    iput p1, p0, Lbr/com/corridacerta/core/Insights$Bucket;->yellow:I

    goto :goto_0

    .line 31
    :cond_2
    iget p1, p0, Lbr/com/corridacerta/core/Insights$Bucket;->red:I

    add-int/2addr p1, v1

    iput p1, p0, Lbr/com/corridacerta/core/Insights$Bucket;->red:I

    :goto_0
    return-void
.end method

.method public avgPrice()D
    .locals 5

    .line 20
    iget v0, p0, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v0, :cond_0

    iget-wide v1, p0, Lbr/com/corridacerta/core/Insights$Bucket;->price:D

    int-to-double v3, v0

    div-double/2addr v1, v3

    goto :goto_0

    :cond_0
    const-wide/high16 v1, 0x7ff8000000000000L    # Double.NaN

    :goto_0
    return-wide v1
.end method

.method public greenPct()D
    .locals 5

    .line 21
    iget v0, p0, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v0, :cond_0

    iget v1, p0, Lbr/com/corridacerta/core/Insights$Bucket;->green:I

    int-to-double v1, v1

    int-to-double v3, v0

    div-double/2addr v1, v3

    goto :goto_0

    :cond_0
    const-wide/16 v1, 0x0

    :goto_0
    return-wide v1
.end method

.method public rsHour()D
    .locals 6

    .line 19
    iget-wide v0, p0, Lbr/com/corridacerta/core/Insights$Bucket;->min:D

    const-wide/16 v2, 0x0

    cmpl-double v2, v0, v2

    if-lez v2, :cond_0

    iget-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->price:D

    const-wide/high16 v4, 0x404e000000000000L    # 60.0

    div-double/2addr v0, v4

    div-double/2addr v2, v0

    goto :goto_0

    :cond_0
    const-wide/high16 v2, 0x7ff8000000000000L    # Double.NaN

    :goto_0
    return-wide v2
.end method

.method public rsKm()D
    .locals 4

    .line 18
    iget-wide v0, p0, Lbr/com/corridacerta/core/Insights$Bucket;->km:D

    const-wide/16 v2, 0x0

    cmpl-double v2, v0, v2

    if-lez v2, :cond_0

    iget-wide v2, p0, Lbr/com/corridacerta/core/Insights$Bucket;->price:D

    div-double/2addr v2, v0

    goto :goto_0

    :cond_0
    const-wide/high16 v2, 0x7ff8000000000000L    # Double.NaN

    :goto_0
    return-wide v2
.end method
