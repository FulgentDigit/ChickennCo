<?php
declare(strict_types=1);

$pageTitle = "About Us | Chicken & Co Restaurant";
$baseUrl = "https://uhd.com.ng/chickennco/";
$imagePath = "upload/about/";

$restaurantName = "Chicken & Co Restaurant";
$address = "Ibadan Road, Ijebu Ode, Ogun State, Nigeria";
$phone = "+234 913 728 2177";
$openingHours = "Every day: 8:00 AM – 9:00 PM";

$galleryImages = [
    [
        "file" => "4631-albums-5.jpg",
        "title" => "Our Restaurant",
        "description" => "A welcoming place for great food and memorable moments."
    ],
    [
        "file" => "4631-albums-6.jpg",
        "title" => "The Chicken & Co Experience",
        "description" => "Enjoy a wonderful dining experience with us."
    ],
    [
        "file" => "4631-albums-7.jpg",
        "title" => "Made for Good Moments",
        "description" => "Perfect for family, friends, and celebrations."
    ]
];
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title><?= htmlspecialchars($pageTitle) ?></title>

    <meta name="description"
          content="Discover Chicken & Co Restaurant, Ijebu Ode. Great food, warm hospitality, and memorable dining experiences.">

    <meta name="theme-color" content="#101B32">

    <link rel="preconnect" href="https://fonts.googleapis.com">

    <link rel="preconnect"
          href="https://fonts.gstatic.com"
          crossorigin>

    <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700;800&family=Playfair+Display:wght@600;700;800&display=swap"
          rel="stylesheet">

    <style>
        :root {
            --navy: #101B32;
            --orange: #F15A24;
            --yellow: #FFC928;
            --cream: #FFF8EF;
            --white: #FFFFFF;
            --text: #252B39;
            --muted: #737887;
            --radius: 22px;
        }

        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        html {
            scroll-behavior: smooth;
        }

        body {
            font-family: 'DM Sans', sans-serif;
            background: var(--cream);
            color: var(--text);
            line-height: 1.7;
        }

        a {
            text-decoration: none;
            color: inherit;
        }

        img {
            display: block;
            max-width: 100%;
        }

        .container {
            width: min(1180px, 92%);
            margin: auto;
        }

        /* NAVIGATION */

        .navbar {
            background: var(--navy);
            color: var(--white);
            padding: 15px 0;
            position: sticky;
            top: 0;
            z-index: 1000;
            box-shadow: 0 4px 20px rgba(0,0,0,0.12);
        }

        .nav-inner {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 25px;
        }

        .brand {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .brand img {
            width: 53px;
            height: 53px;
            object-fit: contain;
            border-radius: 12px;
            background: white;
        }

        .brand-text {
            font-size: 20px;
            font-weight: 800;
            line-height: 1.2;
        }

        .brand-text span {
            display: block;
            color: var(--yellow);
            font-size: 11px;
            letter-spacing: 2px;
            text-transform: uppercase;
            margin-top: 4px;
        }

        .nav-links {
            display: flex;
            align-items: center;
            gap: 27px;
            font-size: 14px;
            font-weight: 600;
        }

        .nav-links a {
            transition: color 0.3s;
        }

        .nav-links a:hover {
            color: var(--yellow);
        }

        .nav-button {
            background: var(--orange);
            color: white !important;
            padding: 11px 20px;
            border-radius: 30px;
        }

        /* HERO */

        .hero {
            position: relative;
            min-height: 590px;
            display: flex;
            align-items: center;
            overflow: hidden;
            color: white;
            background:
                linear-gradient(
                    90deg,
                    rgba(16,27,50,0.96) 0%,
                    rgba(16,27,50,0.82) 45%,
                    rgba(16,27,50,0.25) 100%
                ),
                url('<?= $imagePath ?>4631-albums-1.jpg')
                center/cover no-repeat;
        }

        .hero-content {
            max-width: 700px;
            padding: 90px 0;
        }

        .eyebrow {
            color: var(--yellow);
            font-size: 13px;
            font-weight: 800;
            letter-spacing: 3px;
            text-transform: uppercase;
            margin-bottom: 20px;
        }

        .hero h1 {
            font-family: 'Playfair Display', serif;
            font-size: clamp(42px, 6vw, 76px);
            line-height: 1.12;
            margin-bottom: 25px;
        }

        .hero h1 span {
            color: var(--yellow);
        }

        .hero p {
            max-width: 570px;
            color: #F2F3F7;
            font-size: 17px;
            margin-bottom: 32px;
        }

        .hero-buttons {
            display: flex;
            flex-wrap: wrap;
            gap: 14px;
        }

        .button {
            display: inline-block;
            padding: 14px 25px;
            border-radius: 35px;
            font-weight: 800;
            font-size: 14px;
            transition: 0.3s;
        }

        .button-primary {
            background: var(--orange);
            color: white;
        }

        .button-primary:hover {
            background: #D94716;
            transform: translateY(-3px);
        }

        .button-outline {
            border: 2px solid white;
            color: white;
        }

        .button-outline:hover {
            background: white;
            color: var(--navy);
        }

        /* INTRO */

        .intro {
            padding: 95px 0;
        }

        .intro-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 65px;
            align-items: center;
        }

        .intro-image {
            position: relative;
        }

        .intro-image img {
            width: 100%;
            height: 480px;
            object-fit: cover;
            border-radius: 25px;
            box-shadow: 0 20px 50px rgba(16,27,50,0.15);
        }

        .image-label {
            position: absolute;
            bottom: 25px;
            left: 25px;
            background: var(--yellow);
            color: var(--navy);
            padding: 13px 20px;
            border-radius: 14px;
            font-weight: 800;
        }

        .section-label {
            color: var(--orange);
            text-transform: uppercase;
            letter-spacing: 3px;
            font-size: 12px;
            font-weight: 800;
            margin-bottom: 15px;
        }

        .section-title {
            font-family: 'Playfair Display', serif;
            font-size: clamp(32px, 4vw, 48px);
            line-height: 1.2;
            color: var(--navy);
            margin-bottom: 25px;
        }

        .intro-text p {
            color: var(--muted);
            margin-bottom: 18px;
            font-size: 15px;
        }

        .signature {
            color: var(--orange);
            font-weight: 800;
            font-size: 17px;
            margin-top: 25px;
        }

        /* VALUES */

        .values {
            background: var(--navy);
            padding: 85px 0;
            color: white;
        }

        .center-heading {
            text-align: center;
            max-width: 700px;
            margin: 0 auto 50px;
        }

        .center-heading .section-title {
            color: white;
        }

        .center-heading p {
            color: #C9CFDB;
        }

        .values-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 25px;
        }

        .value-card {
            background: #1A2945;
            border: 1px solid rgba(255,255,255,0.08);
            padding: 35px 28px;
            border-radius: var(--radius);
            transition: 0.3s;
        }

        .value-card:hover {
            transform: translateY(-7px);
            border-color: var(--yellow);
        }

        .value-icon {
            width: 58px;
            height: 58px;
            border-radius: 16px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: var(--yellow);
            color: var(--navy);
            font-size: 27px;
            margin-bottom: 25px;
        }

        .value-card h3 {
            font-size: 21px;
            margin-bottom: 14px;
        }

        .value-card p {
            color: #C9CFDB;
            font-size: 14px;
        }

        /* MISSION VISION */

        .mission {
            padding: 90px 0;
        }

        .mission-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 25px;
        }

        .mission-card {
            padding: 45px;
            border-radius: 25px;
        }

        .mission-card h3 {
            font-family: 'Playfair Display', serif;
            font-size: 32px;
            margin-bottom: 18px;
        }

        .mission-card p {
            font-size: 15px;
            line-height: 1.9;
        }

        .mission-card.orange {
            background: var(--orange);
            color: white;
        }

        .mission-card.yellow {
            background: var(--yellow);
            color: var(--navy);
        }

        .mission-card .small-label {
            text-transform: uppercase;
            letter-spacing: 2px;
            font-weight: 800;
            font-size: 12px;
            margin-bottom: 18px;
            display: block;
        }

        /* GALLERY */

        .gallery {
            padding: 85px 0;
            background: #F4EDE3;
        }

        .gallery-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 25px;
        }

        .gallery-card {
            background: white;
            border-radius: 20px;
            overflow: hidden;
            box-shadow: 0 10px 30px rgba(16,27,50,0.07);
        }

        .gallery-card img {
            width: 100%;
            height: 270px;
            object-fit: cover;
            transition: transform 0.5s;
        }

        .gallery-card:hover img {
            transform: scale(1.06);
        }

        .gallery-card .gallery-info {
            padding: 24px;
        }

        .gallery-info h3 {
            color: var(--navy);
            font-size: 20px;
            margin-bottom: 8px;
        }

        .gallery-info p {
            color: var(--muted);
            font-size: 14px;
        }

        /* CTA */

        .cta {
            padding: 85px 0;
            text-align: center;
            background: var(--cream);
        }

        .cta-box {
            background: var(--navy);
            padding: 65px 35px;
            border-radius: 30px;
            color: white;
            position: relative;
            overflow: hidden;
        }

        .cta-box h2 {
            font-family: 'Playfair Display', serif;
            font-size: clamp(32px, 5vw, 48px);
            margin-bottom: 18px;
        }

        .cta-box p {
            max-width: 650px;
            margin: 0 auto 30px;
            color: #D5D9E2;
        }

        /* FOOTER */

        .footer {
            background: #0A1223;
            color: white;
            padding: 60px 0 25px;
        }

        .footer-grid {
            display: grid;
            grid-template-columns: 1.4fr 1fr 1fr;
            gap: 45px;
            margin-bottom: 45px;
        }

        .footer h3 {
            color: var(--yellow);
            margin-bottom: 20px;
            font-size: 18px;
        }

        .footer p,
        .footer a {
            color: #C4CAD5;
            font-size: 14px;
        }

        .footer-links {
            display: flex;
            flex-direction: column;
            gap: 12px;
        }

        .footer a:hover {
            color: var(--yellow);
        }

        .footer-bottom {
            border-top: 1px solid rgba(255,255,255,0.1);
            padding-top: 22px;
            text-align: center;
            color: #A8B0BE;
            font-size: 12px;
        }

        /* MOBILE */

        @media (max-width: 900px) {
            .nav-links {
                gap: 15px;
            }

            .intro-grid {
                gap: 35px;
            }

            .values-grid {
                grid-template-columns: 1fr 1fr;
            }

            .gallery-grid {
                grid-template-columns: 1fr 1fr;
            }

            .footer-grid {
                grid-template-columns: 1fr 1fr;
            }
        }

        @media (max-width: 600px) {
            .navbar {
                padding: 12px 0;
            }

            .brand img {
                width: 43px;
                height: 43px;
            }

            .brand-text {
                font-size: 17px;
            }

            .nav-links a:not(.nav-button) {
                display: none;
            }

            .nav-button {
                padding: 9px 14px;
                font-size: 12px;
            }

            .hero {
                min-height: 540px;
                background-position: 60% center;
            }

            .hero-content {
                padding: 70px 0;
            }

            .hero p {
                font-size: 15px;
            }

            .intro,
            .mission,
            .gallery,
            .values,
            .cta {
                padding: 65px 0;
            }

            .intro-grid {
                grid-template-columns: 1fr;
            }

            .intro-image img {
                height: 350px;
            }

            .values-grid {
                grid-template-columns: 1fr;
            }

            .mission-grid {
                grid-template-columns: 1fr;
            }

            .mission-card {
                padding: 32px;
            }

            .gallery-grid {
                grid-template-columns: 1fr;
            }

            .gallery-card img {
                height: 250px;
            }

            .footer-grid {
                grid-template-columns: 1fr;
                gap: 30px;
            }

            .cta-box {
                padding: 45px 25px;
            }
        }
    </style>
</head>

<body>

<!-- NAVIGATION -->
<header class="navbar">
    <div class="container nav-inner">

        <a href="<?= $baseUrl ?>" class="brand">
            <img src="<?= $imagePath ?>ic_logo.jpg"
                 alt="Chicken & Co Logo">

            <div class="brand-text">
                Chicken & Co
                <span>Restaurant</span>
            </div>
        </a>

        <nav class="nav-links">
            <a href="<?= $baseUrl ?>">Home</a>
            <a href="<?= $baseUrl ?>menu.php">Our Menu</a>
            <a href="#about">About Us</a>
            <a href="#gallery">Our Restaurant</a>
            <a href="#contact" class="nav-button">Visit Us</a>
        </nav>

    </div>
</header>

<!-- HERO -->
<section class="hero">
    <div class="container">

        <div class="hero-content">

            <div class="eyebrow">
                Welcome to Chicken & Co
            </div>

            <h1>
                Great Food.<br>
                <span>Exceptional Moments.</span>
            </h1>

            <p>
                Discover a place where delicious meals, warm hospitality,
                and unforgettable dining experiences come together.
                Welcome to Chicken & Co Restaurant, Ijebu Ode.
            </p>

            <div class="hero-buttons">
                <a href="<?= $baseUrl ?>menu.php"
                   class="button button-primary">
                    Explore Our Menu
                </a>

                <a href="#about"
                   class="button button-outline">
                    Discover Our Story
                </a>
            </div>

        </div>

    </div>
</section>

<!-- ABOUT -->
<section class="intro" id="about">
    <div class="container intro-grid">

        <div class="intro-image">

            <img src="<?= $imagePath ?>4631-albums-1.jpg"
                 alt="Chicken & Co Restaurant in Ijebu Ode"
                 loading="lazy">

            <div class="image-label">
                A Taste of Something Special
            </div>

        </div>

        <div class="intro-text">

            <div class="section-label">
                Who We Are
            </div>

            <h2 class="section-title">
                More Than Just a Restaurant
            </h2>

            <p>
                At Chicken & Co Restaurant, we believe that great food
                is more than just a meal — it is an experience worth
                sharing.
            </p>

            <p>
                We are passionate about serving delicious, satisfying
                meals in a welcoming environment where every customer
                feels valued. Whether you are stopping by for a quick
                bite, enjoying a meal with family and friends, or
                celebrating a special moment, we are here to make
                your experience memorable.
            </p>

            <p>
                Located along Ibadan Road, Ijebu Ode, Chicken & Co
                brings together the excitement of modern dining and
                the welcoming spirit of our community.
            </p>

            <p>
                Our goal is simple: to serve great food, provide
                exceptional hospitality, and give our customers
                wonderful reasons to return.
            </p>

            <div class="signature">
                Chicken & Co — Good Food. Good Moments. Always.
            </div>

        </div>

    </div>
</section>

<!-- VALUES -->
<section class="values">
    <div class="container">

        <div class="center-heading">

            <div class="section-label">
                What Makes Us Special
            </div>

            <h2 class="section-title">
                The Chicken & Co Experience
            </h2>

            <p>
                Every detail matters. We strive to create an experience
                that brings together quality food, comfortable dining,
                and genuine hospitality.
            </p>

        </div>

        <div class="values-grid">

            <div class="value-card">
                <div class="value-icon">🍗</div>

                <h3>Great Food & Taste</h3>

                <p>
                    We are dedicated to serving delicious and satisfying
                    meals prepared with care, bringing flavour and
                    enjoyment to every dining experience.
                </p>
            </div>

            <div class="value-card">
                <div class="value-icon">❤️</div>

                <h3>Customer First</h3>

                <p>
                    Your satisfaction matters to us. We strive to make
                    every visit welcoming, enjoyable, and worthy of
                    your trust.
                </p>
            </div>

            <div class="value-card">
                <div class="value-icon">✨</div>

                <h3>Memorable Moments</h3>

                <p>
                    From casual meals to special celebrations,
                    we want Chicken & Co to be part of the moments
                    you remember and cherish.
                </p>
            </div>

        </div>

    </div>
</section>

<!-- MISSION AND VISION -->
<section class="mission">
    <div class="container">

        <div class="center-heading">

            <div class="section-label">
                Our Purpose
            </div>

            <h2 class="section-title">
                Driven by Passion, Guided by Quality
            </h2>

        </div>

        <div class="mission-grid">

            <div class="mission-card orange">

                <span class="small-label">
                    Our Mission
                </span>

                <h3>Serving Happiness, One Meal at a Time</h3>

                <p>
                    To serve delicious and satisfying meals, provide
                    outstanding hospitality, and create enjoyable
                    dining experiences for every customer, every day.
                </p>

            </div>

            <div class="mission-card yellow">

                <span class="small-label">
                    Our Vision
                </span>

                <h3>A Restaurant Brand People Love</h3>

                <p>
                    To become one of the most loved and trusted
                    restaurant brands in Ijebu Ode and beyond,
                    recognised for our food, service, and commitment
                    to memorable customer experiences.
                </p>

            </div>

        </div>

    </div>
</section>

<!-- RESTAURANT GALLERY -->
<section class="gallery" id="gallery">
    <div class="container">

        <div class="center-heading">

            <div class="section-label">
                Take a Look Around
            </div>

            <h2 class="section-title">
                Welcome to Our World
            </h2>

            <p>
                A closer look at the Chicken & Co experience.
                Come in, relax, and enjoy the moments that make
                dining with us special.
            </p>

        </div>

        <div class="gallery-grid">

            <?php foreach ($galleryImages as $image): ?>

                <div class="gallery-card">

                    <img
                        src="<?= $imagePath . htmlspecialchars($image['file']) ?>"
                        alt="<?= htmlspecialchars($image['title']) ?>"
                        loading="lazy">

                    <div class="gallery-info">

                        <h3>
                            <?= htmlspecialchars($image['title']) ?>
                        </h3>

                        <p>
                            <?= htmlspecialchars($image['description']) ?>
                        </p>

                    </div>

                </div>

            <?php endforeach; ?>

        </div>

    </div>
</section>

<!-- CALL TO ACTION -->
<section class="cta">
    <div class="container">

        <div class="cta-box">

            <div class="eyebrow">
                Your Table Awaits
            </div>

            <h2>
                Come Hungry.<br>
                Leave Happy.
            </h2>

            <p>
                Whether you are visiting with friends, sharing a meal
                with family, or simply treating yourself, we look
                forward to welcoming you to Chicken & Co Restaurant.
            </p>

            <a href="<?= $baseUrl ?>menu.php"
               class="button button-primary">
                Discover Our Menu
            </a>

        </div>

    </div>
</section>

<!-- FOOTER -->
<footer class="footer" id="contact">
    <div class="container">

        <div class="footer-grid">

            <div>

                <a href="<?= $baseUrl ?>" class="brand">

                    <img src="<?= $imagePath ?>ic_logo.jpg"
                         alt="Chicken & Co Logo">

                    <div class="brand-text">
                        Chicken & Co
                        <span>Restaurant</span>
                    </div>

                </a>

                <br>

                <p>
                    Great food, exceptional moments, and a welcoming
                    dining experience in Ijebu Ode.
                </p>

            </div>

            <div>

                <h3>Contact Us</h3>

                <div class="footer-links">

                    <p>
                        <?= htmlspecialchars($address) ?>
                    </p>

                    <a href="tel:+2349137282177">
                        <?= htmlspecialchars($phone) ?>
                    </a>

                    <a href="https://www.google.com/maps/search/?api=1&query=Chicken+and+Co+Restaurant+Ijebu+Ode"
                       target="_blank"
                       rel="noopener">
                        Get Directions
                    </a>

                </div>

            </div>

            <div>

                <h3>Opening Hours</h3>

                <div class="footer-links">

                    <p>Monday – Sunday</p>

                    <p>
                        8:00 AM – 9:00 PM
                    </p>

                    <a href="<?= $baseUrl ?>menu.php">
                        Explore Our Menu
                    </a>

                </div>

            </div>

        </div>

        <div class="footer-bottom">

            &copy; <?= date('Y') ?> Chicken & Co Restaurant.
            All Rights Reserved.

        </div>

    </div>
</footer>

</body>
</html>
