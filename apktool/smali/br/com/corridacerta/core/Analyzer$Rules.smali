.class public final Lbr/com/corridacerta/core/Analyzer$Rules;
.super Ljava/lang/Object;
.source "Analyzer.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbr/com/corridacerta/core/Analyzer;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x19
    name = "Rules"
.end annotation


# instance fields
.field public bigRideMinKm:D

.field public bigRidePrice:D

.field public binary:Z

.field public cashIsYellow:Z

.field public costPerKm:D

.field public hourGreen:D

.field public hourYellow:D

.field public kmGreen:D

.field public kmYellow:D

.field public maxPickupKm:D

.field public maxTripKm:D

.field public minPrice:D

.field public newPaxIsYellow:Z

.field public overFranchise:Z

.field public ratingGreen:D

.field public ratingYellow:D

.field public smallRideMinKm:D

.field public smallRidePrice:D

.field public stopIsYellow:Z


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-wide v0, 0x3ffe666666666666L    # 1.9

    .line 14
    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    const-wide v0, 0x3ff999999999999aL    # 1.6

    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    const-wide/high16 v0, 0x4044000000000000L    # 40.0

    .line 15
    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    const-wide/high16 v0, 0x403e000000000000L    # 30.0

    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    const-wide v0, 0x4013666666666666L    # 4.85

    .line 16
    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingGreen:D

    const-wide v0, 0x4012cccccccccccdL    # 4.7

    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingYellow:D

    const-wide/high16 v0, 0x4018000000000000L    # 6.0

    .line 17
    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->minPrice:D

    const-wide/high16 v0, 0x4014000000000000L    # 5.0

    .line 18
    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->maxPickupKm:D

    const-wide/16 v0, 0x0

    .line 19
    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->maxTripKm:D

    const-wide v0, 0x3fde147ae147ae14L    # 0.47

    .line 20
    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    const/4 v0, 0x1

    .line 21
    iput-boolean v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->stopIsYellow:Z

    iput-boolean v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->newPaxIsYellow:Z

    const/4 v1, 0x0

    iput-boolean v1, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->cashIsYellow:Z

    .line 23
    iput-boolean v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->binary:Z

    const-wide/high16 v0, 0x4024000000000000L    # 10.0

    .line 27
    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRidePrice:D

    const-wide v0, 0x3ffccccccccccccdL    # 1.8

    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRideMinKm:D

    const-wide/high16 v0, 0x4028000000000000L    # 12.0

    .line 29
    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRidePrice:D

    const-wide/high16 v0, 0x3ff8000000000000L    # 1.5

    iput-wide v0, p0, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRideMinKm:D

    return-void
.end method
