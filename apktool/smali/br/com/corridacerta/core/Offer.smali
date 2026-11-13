.class public final Lbr/com/corridacerta/core/Offer;
.super Ljava/lang/Object;
.source "Offer.java"


# static fields
.field public static final INDRIVE:Ljava/lang/String; = "indrive"

.field public static final P99:Ljava/lang/String; = "99"

.field public static final UBER:Ljava/lang/String; = "uber"


# instance fields
.field public rotaOrder:Ljava/lang/String;

.field public accepted:Z

.field public addresses:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field public cash:Z

.field public category:Ljava/lang/String;

.field public exclusive:Z

.field public hasStop:Z

.field public id:J

.field public kmCorrected:Z

.field public longTrip:Z

.field public marketPickup:Z

.field public newPassenger:Z

.field public partial:Z

.field public pickupKm:D

.field public pickupMin:D

.field public platform:Ljava/lang/String;

.field public platformRsKm:D

.field public price:D

.field public rating:D

.field public ratingCount:I

.field public tripKm:D

.field public tripMin:D


# direct methods
.method public constructor <init>()V
    .locals 4

    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-wide/high16 v0, 0x7ff8000000000000L    # Double.NaN

    .line 15
    iput-wide v0, p0, Lbr/com/corridacerta/core/Offer;->price:D

    const-wide/16 v2, 0x0

    .line 16
    iput-wide v2, p0, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    iput-wide v2, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    .line 17
    iput-wide v2, p0, Lbr/com/corridacerta/core/Offer;->tripMin:D

    iput-wide v2, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    .line 18
    iput-wide v0, p0, Lbr/com/corridacerta/core/Offer;->rating:D

    const/4 v2, -0x1

    .line 19
    iput v2, p0, Lbr/com/corridacerta/core/Offer;->ratingCount:I

    .line 22
    iput-wide v0, p0, Lbr/com/corridacerta/core/Offer;->platformRsKm:D

    .line 24
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    return-void
.end method


# virtual methods
.method public platformLabel()Ljava/lang/String;
    .locals 2

    const-string v0, "rota77"
    iget-object v1, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :rota_other
    const-string v0, "Rota 77"
    return-object v0
    :rota_other
    .line 38
    const-string v0, "uber"

    iget-object v1, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string v0, "Uber"

    return-object v0

    .line 39
    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    const-string v1, "99"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_1

    return-object v1

    .line 40
    :cond_1
    const-string v0, "indrive"

    iget-object v1, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_2

    const-string v0, "inDrive"

    return-object v0

    .line 41
    :cond_2
    const-string v0, "Outro"

    return-object v0
.end method

.method public signature()Ljava/lang/String;
    .locals 6

    .line 34
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    iget-object v1, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "|"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->price:D

    const-wide/high16 v4, 0x4059000000000000L    # 100.0

    mul-double/2addr v2, v4

    invoke-static {v2, v3}, Ljava/lang/Math;->round(D)J

    move-result-wide v2

    invoke-virtual {v0, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    iget-wide v1, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    const-wide/high16 v3, 0x4024000000000000L    # 10.0

    mul-double/2addr v1, v3

    invoke-static {v1, v2}, Ljava/lang/Math;->round(D)J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    iget-object v1, p0, Lbr/com/corridacerta/core/Offer;->rotaOrder:Ljava/lang/String;
    if-eqz v1, :without_rota_order
    const-string v2, "|os:"
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    :without_rota_order
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method public totalKm()D
    .locals 4

    .line 29
    iget-wide v0, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    add-double/2addr v0, v2

    return-wide v0
.end method

.method public totalMin()D
    .locals 4

    .line 30
    iget-wide v0, p0, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->tripMin:D

    add-double/2addr v0, v2

    return-wide v0
.end method
