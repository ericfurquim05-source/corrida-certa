.class public final Lbr/com/corridacerta/core/Insights;
.super Ljava/lang/Object;
.source "Insights.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lbr/com/corridacerta/core/Insights$Bucket;,
        Lbr/com/corridacerta/core/Insights$Window;
    }
.end annotation


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static bestWindows([Lbr/com/corridacerta/core/Insights$Bucket;II)Ljava/util/List;
    .locals 12
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "([",
            "Lbr/com/corridacerta/core/Insights$Bucket;",
            "II)",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Insights$Window;",
            ">;"
        }
    .end annotation

    .line 110
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    const/4 v1, 0x0

    move v2, v1

    :goto_0
    const/4 v3, 0x2

    const/16 v4, 0x18

    if-ge v2, v4, :cond_2

    .line 112
    new-instance v5, Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-direct {v5}, Lbr/com/corridacerta/core/Insights$Bucket;-><init>()V

    move v6, v1

    :goto_1
    if-ge v6, v3, :cond_0

    add-int v7, v2, v6

    .line 114
    rem-int/2addr v7, v4

    aget-object v7, p0, v7

    .line 115
    iget v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    iget v9, v7, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    add-int/2addr v8, v9

    iput v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    iget-wide v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->price:D

    iget-wide v10, v7, Lbr/com/corridacerta/core/Insights$Bucket;->price:D

    add-double/2addr v8, v10

    iput-wide v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->price:D

    iget-wide v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->km:D

    iget-wide v10, v7, Lbr/com/corridacerta/core/Insights$Bucket;->km:D

    add-double/2addr v8, v10

    iput-wide v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->km:D

    iget-wide v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->min:D

    iget-wide v10, v7, Lbr/com/corridacerta/core/Insights$Bucket;->min:D

    add-double/2addr v8, v10

    iput-wide v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->min:D

    .line 116
    iget v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->green:I

    iget v9, v7, Lbr/com/corridacerta/core/Insights$Bucket;->green:I

    add-int/2addr v8, v9

    iput v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->green:I

    iget v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->yellow:I

    iget v9, v7, Lbr/com/corridacerta/core/Insights$Bucket;->yellow:I

    add-int/2addr v8, v9

    iput v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->yellow:I

    iget v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->red:I

    iget v9, v7, Lbr/com/corridacerta/core/Insights$Bucket;->red:I

    add-int/2addr v8, v9

    iput v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->red:I

    .line 117
    iget v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->accepted:I

    iget v9, v7, Lbr/com/corridacerta/core/Insights$Bucket;->accepted:I

    add-int/2addr v8, v9

    iput v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->accepted:I

    iget-wide v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->acceptedPrice:D

    iget-wide v10, v7, Lbr/com/corridacerta/core/Insights$Bucket;->acceptedPrice:D

    add-double/2addr v8, v10

    iput-wide v8, v5, Lbr/com/corridacerta/core/Insights$Bucket;->acceptedPrice:D

    add-int/lit8 v6, v6, 0x1

    goto :goto_1

    .line 119
    :cond_0
    iget v4, v5, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lt v4, p1, :cond_1

    iget-wide v6, v5, Lbr/com/corridacerta/core/Insights$Bucket;->km:D

    const-wide/16 v8, 0x0

    cmpl-double v4, v6, v8

    if-lez v4, :cond_1

    new-instance v4, Lbr/com/corridacerta/core/Insights$Window;

    invoke-direct {v4, v2, v3, v5}, Lbr/com/corridacerta/core/Insights$Window;-><init>(IILbr/com/corridacerta/core/Insights$Bucket;)V

    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_1
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 121
    :cond_2
    new-instance p0, Lbr/com/corridacerta/core/Insights$$ExternalSyntheticLambda0;

    invoke-direct {p0}, Lbr/com/corridacerta/core/Insights$$ExternalSyntheticLambda0;-><init>()V

    invoke-interface {v0, p0}, Ljava/util/List;->sort(Ljava/util/Comparator;)V

    .line 122
    new-instance p0, Ljava/util/ArrayList;

    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 123
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p1

    :cond_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_6

    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lbr/com/corridacerta/core/Insights$Window;

    .line 125
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :cond_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_5

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lbr/com/corridacerta/core/Insights$Window;

    .line 126
    iget v2, v2, Lbr/com/corridacerta/core/Insights$Window;->startHour:I

    iget v4, v0, Lbr/com/corridacerta/core/Insights$Window;->startHour:I

    sub-int/2addr v2, v4

    invoke-static {v2}, Ljava/lang/Math;->abs(I)I

    move-result v2

    rsub-int/lit8 v4, v2, 0x18

    .line 127
    invoke-static {v2, v4}, Ljava/lang/Math;->min(II)I

    move-result v2

    if-ge v2, v3, :cond_4

    goto :goto_2

    .line 129
    :cond_5
    invoke-interface {p0, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 130
    :goto_2
    invoke-interface {p0}, Ljava/util/List;->size()I

    move-result v0

    if-lt v0, p2, :cond_3

    :cond_6
    return-object p0
.end method

.method public static byCategory(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)Ljava/util/Map;
    .locals 4
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;",
            "Lbr/com/corridacerta/core/Analyzer$Rules;",
            ")",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Lbr/com/corridacerta/core/Insights$Bucket;",
            ">;"
        }
    .end annotation

    .line 95
    new-instance v0, Ljava/util/LinkedHashMap;

    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 96
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_2

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lbr/com/corridacerta/core/Offer;

    .line 97
    iget-object v2, v1, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    if-eqz v2, :cond_0

    iget-object v2, v1, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    goto :goto_1

    :cond_0
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v1}, Lbr/com/corridacerta/core/Offer;->platformLabel()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, " (sem categoria)"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    .line 98
    :goto_1
    invoke-interface {v0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lbr/com/corridacerta/core/Insights$Bucket;

    if-nez v3, :cond_1

    .line 99
    new-instance v3, Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-direct {v3}, Lbr/com/corridacerta/core/Insights$Bucket;-><init>()V

    invoke-interface {v0, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    :cond_1
    invoke-static {v1, p1}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v2

    invoke-virtual {v3, v1, v2}, Lbr/com/corridacerta/core/Insights$Bucket;->add(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    goto :goto_0

    :cond_2
    return-object v0
.end method

.method public static byHour(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)[Lbr/com/corridacerta/core/Insights$Bucket;
    .locals 5
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;",
            "Lbr/com/corridacerta/core/Analyzer$Rules;",
            ")[",
            "Lbr/com/corridacerta/core/Insights$Bucket;"
        }
    .end annotation

    const/16 v0, 0x18

    .line 58
    new-array v1, v0, [Lbr/com/corridacerta/core/Insights$Bucket;

    const/4 v2, 0x0

    :goto_0
    if-ge v2, v0, :cond_0

    .line 59
    new-instance v3, Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-direct {v3}, Lbr/com/corridacerta/core/Insights$Bucket;-><init>()V

    aput-object v3, v1, v2

    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 60
    :cond_0
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    .line 61
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_1

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lbr/com/corridacerta/core/Offer;

    .line 62
    iget-wide v3, v2, Lbr/com/corridacerta/core/Offer;->id:J

    invoke-virtual {v0, v3, v4}, Ljava/util/Calendar;->setTimeInMillis(J)V

    const/16 v3, 0xb

    .line 63
    invoke-virtual {v0, v3}, Ljava/util/Calendar;->get(I)I

    move-result v3

    aget-object v3, v1, v3

    invoke-static {v2, p1}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v4

    invoke-virtual {v3, v2, v4}, Lbr/com/corridacerta/core/Insights$Bucket;->add(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    goto :goto_1

    :cond_1
    return-object v1
.end method

.method public static byPlatform(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)Ljava/util/Map;
    .locals 4
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;",
            "Lbr/com/corridacerta/core/Analyzer$Rules;",
            ")",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Lbr/com/corridacerta/core/Insights$Bucket;",
            ">;"
        }
    .end annotation

    .line 82
    new-instance v0, Ljava/util/LinkedHashMap;

    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 83
    new-instance v1, Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-direct {v1}, Lbr/com/corridacerta/core/Insights$Bucket;-><init>()V

    const-string v2, "uber"

    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    new-instance v1, Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-direct {v1}, Lbr/com/corridacerta/core/Insights$Bucket;-><init>()V

    const-string v2, "99"

    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    new-instance v1, Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-direct {v1}, Lbr/com/corridacerta/core/Insights$Bucket;-><init>()V

    const-string v2, "indrive"

    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :cond_0
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_1

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lbr/com/corridacerta/core/Offer;

    .line 87
    iget-object v2, v1, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-interface {v0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lbr/com/corridacerta/core/Insights$Bucket;

    if-eqz v2, :cond_0

    .line 88
    invoke-static {v1, p1}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v3

    invoke-virtual {v2, v1, v3}, Lbr/com/corridacerta/core/Insights$Bucket;->add(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    goto :goto_0

    :cond_1
    return-object v0
.end method

.method public static byWeekday(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)[Lbr/com/corridacerta/core/Insights$Bucket;
    .locals 6
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;",
            "Lbr/com/corridacerta/core/Analyzer$Rules;",
            ")[",
            "Lbr/com/corridacerta/core/Insights$Bucket;"
        }
    .end annotation

    const/4 v0, 0x7

    .line 70
    new-array v1, v0, [Lbr/com/corridacerta/core/Insights$Bucket;

    const/4 v2, 0x0

    :goto_0
    if-ge v2, v0, :cond_0

    .line 71
    new-instance v3, Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-direct {v3}, Lbr/com/corridacerta/core/Insights$Bucket;-><init>()V

    aput-object v3, v1, v2

    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 72
    :cond_0
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v2

    .line 73
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_1

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lbr/com/corridacerta/core/Offer;

    .line 74
    iget-wide v4, v3, Lbr/com/corridacerta/core/Offer;->id:J

    invoke-virtual {v2, v4, v5}, Ljava/util/Calendar;->setTimeInMillis(J)V

    .line 75
    invoke-virtual {v2, v0}, Ljava/util/Calendar;->get(I)I

    move-result v4

    add-int/lit8 v4, v4, 0x5

    rem-int/2addr v4, v0

    .line 76
    aget-object v4, v1, v4

    invoke-static {v3, p1}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v5

    invoke-virtual {v4, v3, v5}, Lbr/com/corridacerta/core/Insights$Bucket;->add(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    goto :goto_1

    :cond_1
    return-object v1
.end method

.method static synthetic lambda$bestWindows$0(Lbr/com/corridacerta/core/Insights$Window;Lbr/com/corridacerta/core/Insights$Window;)I
    .locals 2

    .line 121
    iget-object p1, p1, Lbr/com/corridacerta/core/Insights$Window;->stats:Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-virtual {p1}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v0

    iget-object p0, p0, Lbr/com/corridacerta/core/Insights$Window;->stats:Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-virtual {p0}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide p0

    invoke-static {v0, v1, p0, p1}, Ljava/lang/Double;->compare(DD)I

    move-result p0

    return p0
.end method

.method public static total(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Insights$Bucket;
    .locals 3
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;",
            "Lbr/com/corridacerta/core/Analyzer$Rules;",
            ")",
            "Lbr/com/corridacerta/core/Insights$Bucket;"
        }
    .end annotation

    .line 52
    new-instance v0, Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-direct {v0}, Lbr/com/corridacerta/core/Insights$Bucket;-><init>()V

    .line 53
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_0

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lbr/com/corridacerta/core/Offer;

    invoke-static {v1, p1}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Lbr/com/corridacerta/core/Insights$Bucket;->add(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    goto :goto_0

    :cond_0
    return-object v0
.end method
