.class public final Lbr/com/corridacerta/TagOffer99;
.super Ljava/lang/Object;
.source "TagOffer99.java"


# static fields
.field private static final VALUE:Ljava/lang/String; = "([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static hourly(Lbr/com/corridacerta/core/Offer;)D
    .locals 6

    .line 12
    iget-wide v0, p0, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->tripMin:D

    add-double/2addr v0, v2

    iget-boolean v2, p0, Lbr/com/corridacerta/core/Offer;->partial:Z

    if-nez v2, :cond_0

    invoke-static {v0, v1}, Ljava/lang/Double;->isFinite(D)Z

    move-result v2

    if-eqz v2, :cond_0

    const-wide/16 v2, 0x0

    cmpl-double v2, v0, v2

    if-lez v2, :cond_0

    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->price:D

    const-wide/high16 v4, 0x404e000000000000L    # 60.0

    mul-double/2addr v2, v4

    div-double/2addr v2, v0

    goto :goto_0

    :cond_0
    const-wide/high16 v2, 0x7ff8000000000000L    # Double.NaN

    :goto_0
    return-wide v2
.end method

.method private static money(Ljava/lang/String;)D
    .locals 2

    .line 6
    const-string v0, "."

    const-string v1, ""

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    const/16 v0, 0x2c

    const/16 v1, 0x2e

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v0

    return-wide v0
.end method

.method public static parse(Ljava/util/List;)Lbr/com/corridacerta/core/Offer;
    .locals 11
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;)",
            "Lbr/com/corridacerta/core/Offer;"
        }
    .end annotation

    .line 7
    const-string v0, " "

    invoke-static {v0, p0}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lbr/com/corridacerta/Receipt99;->normalized(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "seus ganhos"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    const/4 v2, 0x0

    if-nez v1, :cond_c

    const-string v1, "confirmar oferta"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_c

    const-string v1, "aguardando passageiro"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_c

    const-string v1, "passageiro confirmando"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_0

    goto/16 :goto_6

    :cond_0
    const-string v1, "aceitar (?:por\\s*r\\$\\s*([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])|corrida)"

    invoke-static {v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v1

    invoke-virtual {v1}, Ljava/util/regex/Matcher;->find()Z

    move-result v3

    if-nez v3, :cond_1

    return-object v2

    :cond_1
    const/4 v3, 0x1

    invoke-virtual {v1, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v4

    const-wide/high16 v5, 0x7ff8000000000000L    # Double.NaN

    if-eqz v4, :cond_2

    :goto_0
    invoke-virtual {v1, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/TagOffer99;->money(Ljava/lang/String;)D

    move-result-wide v7

    goto :goto_1

    :cond_2
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :cond_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-nez v1, :cond_4

    move-wide v7, v5

    goto :goto_1

    :cond_4
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    const-string v4, "^r\\$\\s*([0-9]+(?:\\.[0-9]{3})*,[0-9]{2})(?![0-9])$"

    invoke-static {v4}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v4

    invoke-static {v1}, Lbr/com/corridacerta/Receipt99;->normalized(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v4, v1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v1

    invoke-virtual {v1}, Ljava/util/regex/Matcher;->find()Z

    move-result v4

    if-eqz v4, :cond_3

    goto :goto_0

    :goto_1
    invoke-static {v7, v8}, Ljava/lang/Double;->isFinite(D)Z

    move-result p0

    if-eqz p0, :cond_c

    const-wide/16 v9, 0x0

    cmpg-double p0, v7, v9

    if-gtz p0, :cond_5

    goto/16 :goto_6

    .line 8
    :cond_5
    new-instance p0, Lbr/com/corridacerta/core/Offer;

    invoke-direct {p0}, Lbr/com/corridacerta/core/Offer;-><init>()V

    const-string v1, "99"

    iput-object v1, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    iput-wide v7, p0, Lbr/com/corridacerta/core/Offer;->price:D

    invoke-static {v0}, Lbr/com/corridacerta/Receipt99;->distances(Ljava/lang/String;)[D

    move-result-object v1

    const/4 v4, 0x0

    if-nez v1, :cond_6

    move v2, v3

    goto :goto_2

    :cond_6
    move v2, v4

    :goto_2
    iput-boolean v2, p0, Lbr/com/corridacerta/core/Offer;->partial:Z

    if-nez v1, :cond_7

    move-wide v7, v5

    goto :goto_3

    :cond_7
    aget-wide v7, v1, v4

    :goto_3
    iput-wide v7, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    if-nez v1, :cond_8

    move-wide v7, v5

    goto :goto_4

    :cond_8
    aget-wide v7, v1, v3

    :goto_4
    iput-wide v7, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    iput-wide v5, p0, Lbr/com/corridacerta/core/Offer;->tripMin:D

    iput-wide v5, p0, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    iput-wide v5, p0, Lbr/com/corridacerta/core/Offer;->rating:D

    .line 9
    const-string v1, "([0-9]+)\\s*min(?:utos)?\\s*\\(\\s*[0-9]+(?:[.,][0-9]+)?\\s*(?:km|m)\\s*\\)"

    invoke-static {v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v1

    new-instance v5, Ljava/util/ArrayList;

    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    :goto_5
    invoke-virtual {v1}, Ljava/util/regex/Matcher;->find()Z

    move-result v2

    if-nez v2, :cond_b

    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    move-result v1

    const/4 v2, 0x2

    if-ne v1, v2, :cond_9

    invoke-virtual {v5, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Double;

    invoke-virtual {v1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v1

    iput-wide v1, p0, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    invoke-virtual {v5, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Double;

    invoke-virtual {v1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v1

    iput-wide v1, p0, Lbr/com/corridacerta/core/Offer;->tripMin:D

    .line 10
    :cond_9
    const-string v1, "dinheiro"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    iput-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->cash:Z

    const-string v1, "\\bparadas?\\b"

    invoke-static {v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v1

    invoke-virtual {v1}, Ljava/util/regex/Matcher;->find()Z

    move-result v1

    iput-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->hasStop:Z

    const-string v1, "novo passageiro"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_a

    const-string v1, "novo usuario"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_a

    move v3, v4

    :cond_a
    iput-boolean v3, p0, Lbr/com/corridacerta/core/Offer;->newPassenger:Z

    const-string v1, "exclusiv"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    iput-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->exclusive:Z

    const-string v1, "viagem longa"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    iput-boolean v0, p0, Lbr/com/corridacerta/core/Offer;->longTrip:Z

    return-object p0

    .line 9
    :cond_b
    invoke-virtual {v1, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v6

    invoke-static {v6, v7}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v2

    invoke-virtual {v5, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    goto :goto_5

    .line 7
    :cond_c
    :goto_6
    return-object v2
.end method
