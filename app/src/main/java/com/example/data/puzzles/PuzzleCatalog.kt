package com.example.data.puzzles

import com.example.data.model.BoardWordPlacement
import com.example.data.model.GridDirection
import com.example.data.model.PuzzleLevel
import java.util.Calendar

object PuzzleCatalog {

    val campaignLevels: List<PuzzleLevel> = listOf(
        PuzzleLevel(
            levelNumber = 1,
            title = "Gentle Breeze",
            letters = listOf('B', 'L', 'O', 'W'),
            rows = 4,
            cols = 4,
            placements = listOf(
                BoardWordPlacement("LOW", 0, 1, GridDirection.ACROSS, "Close to the ground; not high."),
                BoardWordPlacement("BOW", 1, 0, GridDirection.ACROSS, "To bend forward, or a curved weapon for arrows."),
                BoardWordPlacement("BOWL", 2, 0, GridDirection.ACROSS, "A round, deep dish used for serving food."),
                BoardWordPlacement("BLOW", 3, 0, GridDirection.ACROSS, "To move air swiftly, like wind.")
            ),
            bonusDictionary = mapOf(
                "OWL" to "A nocturnal bird of prey with large eyes.",
                "LOB" to "To toss or hit in a high gentle arc."
            )
        ),
        PuzzleLevel(
            levelNumber = 2,
            title = "Search Light",
            letters = listOf('G', 'O', 'O', 'G', 'L', 'E'),
            rows = 4,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("LOGE", 0, 1, GridDirection.ACROSS, "A private box or balcony in a theater."),
                BoardWordPlacement("LOGO", 1, 1, GridDirection.ACROSS, "A distinctive symbol or emblem for a brand."),
                BoardWordPlacement("OGLE", 2, 1, GridDirection.ACROSS, "To look at intently with admiration."),
                BoardWordPlacement("GOOGLE", 3, 0, GridDirection.ACROSS, "A giant number (10^100) or to search the web.")
            ),
            bonusDictionary = mapOf(
                "LOG" to "A section of a felled tree trunk, or a journal.",
                "EGO" to "A person's sense of self-importance.",
                "GEL" to "A semi-solid jelly-like substance.",
                "LEG" to "A limb used for standing and walking.",
                "GOO" to "A thick, sticky substance.",
                "OLE" to "A traditional shout of cheer or approval."
            )
        ),
        PuzzleLevel(
            levelNumber = 3,
            title = "Starlight",
            letters = listOf('S', 'T', 'A', 'R'),
            rows = 4,
            cols = 5,
            placements = listOf(
                BoardWordPlacement("STAR", 0, 0, GridDirection.ACROSS, "A luminous ball of plasma in the night sky."),
                BoardWordPlacement("TARS", 0, 1, GridDirection.DOWN, "Dark viscous liquids distilled from wood or coal."),
                BoardWordPlacement("ARTS", 1, 1, GridDirection.ACROSS, "Creative disciplines like painting and music."),
                BoardWordPlacement("ART", 0, 2, GridDirection.DOWN, "Expression of human skill and imagination."),
                BoardWordPlacement("TAR", 2, 2, GridDirection.ACROSS, "Dark thick liquid used to surface roads."),
                BoardWordPlacement("SAT", 3, 1, GridDirection.ACROSS, "Rested weight on a chair or bench.")
            ),
            bonusDictionary = mapOf(
                "RAT" to "A medium-sized long-tailed rodent.",
                "RATS" to "Plural of rat.",
                "TSAR" to "An emperor of Russia before 1917."
            )
        ),
        PuzzleLevel(
            levelNumber = 4,
            title = "Emerald Leaf",
            letters = listOf('L', 'E', 'A', 'F'),
            rows = 5,
            cols = 4,
            placements = listOf(
                BoardWordPlacement("FLEA", 0, 0, GridDirection.ACROSS, "A tiny jumping insect."),
                BoardWordPlacement("LEAF", 0, 1, GridDirection.DOWN, "A flat green blade on a plant stem."),
                BoardWordPlacement("ELF", 1, 1, GridDirection.ACROSS, "A small woodland spirit in folklore."),
                BoardWordPlacement("ALE", 2, 1, GridDirection.ACROSS, "A traditional brewed malt beverage."),
                BoardWordPlacement("LEA", 2, 2, GridDirection.DOWN, "An open grassy meadow or field.")
            ),
            bonusDictionary = mapOf(
                "FEAL" to "Loyal or faithful in classic literature."
            )
        ),
        PuzzleLevel(
            levelNumber = 5,
            title = "Golden Flame",
            letters = listOf('F', 'L', 'A', 'M', 'E'),
            rows = 7,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("FLAME", 0, 0, GridDirection.ACROSS, "The bright glowing body of a fire."),
                BoardWordPlacement("LEAF", 0, 1, GridDirection.DOWN, "A green blade on a tree branch."),
                BoardWordPlacement("MEAL", 0, 3, GridDirection.DOWN, "Food served and eaten at one sitting."),
                BoardWordPlacement("ELM", 1, 3, GridDirection.ACROSS, "A tall deciduous shade tree."),
                BoardWordPlacement("FAME", 3, 1, GridDirection.DOWN, "The state of being widely known."),
                BoardWordPlacement("MALE", 5, 1, GridDirection.ACROSS, "Relating to the masculine gender.")
            ),
            bonusDictionary = mapOf(
                "ELF" to "A mythical woodland sprite.",
                "ALE" to "Brewed malt drink.",
                "LEA" to "A grassy meadow.",
                "LAME" to "Weak or unconvincing; lacking strength.",
                "LAM" to "To escape hurriedly."
            )
        ),
        PuzzleLevel(
            levelNumber = 6,
            title = "Ocean Tide",
            letters = listOf('W', 'A', 'T', 'E', 'R'),
            rows = 6,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("WATER", 0, 0, GridDirection.ACROSS, "Clear liquid essential for all life."),
                BoardWordPlacement("WEAR", 0, 0, GridDirection.DOWN, "To have clothing on one's body."),
                BoardWordPlacement("TEAR", 0, 2, GridDirection.DOWN, "A drop from the eye, or to rip."),
                BoardWordPlacement("EAT", 1, 2, GridDirection.ACROSS, "To take food into the body."),
                BoardWordPlacement("RATE", 3, 2, GridDirection.ACROSS, "A measured speed, price, or ratio."),
                BoardWordPlacement("EAR", 3, 5, GridDirection.DOWN, "The organ of hearing.")
            ),
            bonusDictionary = mapOf(
                "ART" to "Creative visual expression.",
                "TEA" to "An aromatic drink steeped from leaves.",
                "ERA" to "A long and distinct period of history.",
                "ARE" to "Present tense plural of be.",
                "WAR" to "Armed conflict between nations.",
                "RAW" to "Uncooked or in a natural state.",
                "WET" to "Covered or saturated with liquid.",
                "RAT" to "A long-tailed rodent.",
                "TAR" to "A dark viscous liquid."
            )
        ),
        PuzzleLevel(
            levelNumber = 7,
            title = "Forest Trail",
            letters = listOf('T', 'R', 'A', 'I', 'L'),
            rows = 6,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("TRAIL", 0, 0, GridDirection.ACROSS, "A beaten path through wilderness."),
                BoardWordPlacement("TAIL", 0, 0, GridDirection.DOWN, "The hindmost flexible appendage of an animal."),
                BoardWordPlacement("RAIL", 0, 1, GridDirection.DOWN, "A horizontal bar or steel train track."),
                BoardWordPlacement("AIR", 1, 1, GridDirection.ACROSS, "The invisible gaseous mixture we breathe."),
                BoardWordPlacement("LIAR", 3, 1, GridDirection.ACROSS, "Someone who tells untruths."),
                BoardWordPlacement("ART", 3, 3, GridDirection.DOWN, "Creative expression through craft.")
            ),
            bonusDictionary = mapOf(
                "LIT" to "Illuminated or ignited.",
                "RAT" to "A medium-sized rodent.",
                "TAR" to "Dark viscous road substance.",
                "LAT" to "Short for latitude or back muscle.",
                "LAIR" to "A wild animal's resting den."
            )
        ),
        PuzzleLevel(
            levelNumber = 8,
            title = "Amber Hive",
            letters = listOf('H', 'O', 'N', 'E', 'Y'),
            rows = 5,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("HONEY", 0, 0, GridDirection.ACROSS, "Sweet golden nectar made by bees."),
                BoardWordPlacement("HONE", 0, 0, GridDirection.DOWN, "To sharpen or refine a skill."),
                BoardWordPlacement("ONE", 0, 1, GridDirection.DOWN, "The single whole number 1."),
                BoardWordPlacement("EON", 3, 0, GridDirection.ACROSS, "An indefinitely long period of time."),
                BoardWordPlacement("YON", 0, 4, GridDirection.DOWN, "Over there; at a distance.")
            ),
            bonusDictionary = mapOf(
                "HEN" to "An adult female chicken.",
                "HEY" to "An exclamation to attract attention.",
                "HOE" to "A long-handled gardening tool.",
                "YEN" to "A strong longing or Japanese currency."
            )
        ),
        PuzzleLevel(
            levelNumber = 9,
            title = "Stone Bridge",
            letters = listOf('S', 'T', 'O', 'N', 'E'),
            rows = 6,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("STONE", 0, 0, GridDirection.ACROSS, "Hard solid mineral matter; rock."),
                BoardWordPlacement("TONES", 0, 1, GridDirection.DOWN, "Distinct pitches or shades of color."),
                BoardWordPlacement("NOTE", 0, 3, GridDirection.DOWN, "A brief written reminder or musical sound."),
                BoardWordPlacement("NETS", 2, 1, GridDirection.ACROSS, "Meshed fabrics used for catching fish or balls."),
                BoardWordPlacement("SENT", 4, 1, GridDirection.ACROSS, "Dispatched to a destination.")
            ),
            bonusDictionary = mapOf(
                "TONE" to "A vocal inflection or musical pitch.",
                "NEST" to "A bird's home for eggs.",
                "NOSE" to "Facial organ for smelling.",
                "ONES" to "Single units or small bills.",
                "TEN" to "The number 10.",
                "TOE" to "A digit of the foot.",
                "NOT" to "Used to form a negative statement.",
                "SON" to "A male child.",
                "SET" to "To put or place in position."
            )
        ),
        PuzzleLevel(
            levelNumber = 10,
            title = "Warm Hearth",
            letters = listOf('H', 'E', 'A', 'R', 'T'),
            rows = 6,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("HEART", 0, 0, GridDirection.ACROSS, "The muscular organ that pumps blood."),
                BoardWordPlacement("EARTH", 0, 1, GridDirection.DOWN, "Our home planet, or rich soil."),
                BoardWordPlacement("RATE", 0, 3, GridDirection.DOWN, "A measured speed, frequency, or price."),
                BoardWordPlacement("RAT", 2, 1, GridDirection.ACROSS, "A medium-sized long-tailed rodent."),
                BoardWordPlacement("HEAT", 4, 1, GridDirection.ACROSS, "Warmth or thermal energy.")
            ),
            bonusDictionary = mapOf(
                "HATE" to "Intense dislike.",
                "HARE" to "A fast-running mammal related to rabbits.",
                "HEAR" to "To perceive sound with the ear.",
                "TEAR" to "A drop from the eye, or to rip.",
                "ERA" to "A distinct historical period.",
                "EAR" to "Organ of hearing.",
                "TEA" to "Steeped leafy beverage.",
                "EAT" to "To consume food.",
                "ART" to "Visual or creative expression."
            )
        ),
        PuzzleLevel(
            levelNumber = 11,
            title = "Quiet Harbor",
            letters = listOf('S', 'H', 'O', 'R', 'E'),
            rows = 4,
            cols = 5,
            placements = listOf(
                BoardWordPlacement("SHORE", 0, 0, GridDirection.ACROSS, "The land along the edge of the sea."),
                BoardWordPlacement("SHOE", 0, 0, GridDirection.DOWN, "A covering worn on the foot."),
                BoardWordPlacement("HERO", 0, 1, GridDirection.DOWN, "A person admired for great bravery."),
                BoardWordPlacement("ROSE", 0, 3, GridDirection.DOWN, "A fragrant flowering garden plant."),
                BoardWordPlacement("HER", 1, 0, GridDirection.ACROSS, "Belonging to a female person."),
                BoardWordPlacement("ORE", 3, 1, GridDirection.ACROSS, "Naturally occurring rock containing metal.")
            ),
            bonusDictionary = mapOf(
                "HORSE" to "A large hoofed mammal used for riding.",
                "HOSE" to "A flexible tube for conveying water.",
                "SORE" to "Painful or aching.",
                "HERS" to "Belonging to her.",
                "ROES" to "Small deer or fish eggs.",
                "SHE" to "Pronoun referring to a female.",
                "ROE" to "Fish eggs or a small deer."
            )
        ),
        PuzzleLevel(
            levelNumber = 12,
            title = "Garden Bloom",
            letters = listOf('P', 'L', 'A', 'N', 'T'),
            rows = 5,
            cols = 5,
            placements = listOf(
                BoardWordPlacement("PLANT", 0, 0, GridDirection.ACROSS, "A living organism like a tree, herb, or fern."),
                BoardWordPlacement("PLAN", 0, 0, GridDirection.DOWN, "A detailed proposal for achieving something."),
                BoardWordPlacement("LAP", 0, 1, GridDirection.DOWN, "One complete circuit of a track."),
                BoardWordPlacement("ANT", 0, 2, GridDirection.DOWN, "A tiny social insect living in colonies."),
                BoardWordPlacement("APT", 2, 0, GridDirection.ACROSS, "Quick to learn or well suited."),
                BoardWordPlacement("TAP", 0, 4, GridDirection.DOWN, "A gentle touch or water faucet.")
            ),
            bonusDictionary = mapOf(
                "NAP" to "A short daytime sleep.",
                "PAT" to "A gentle tap with the flat hand.",
                "TAN" to "A warm yellowish-brown color.",
                "PAN" to "A flat metal container for cooking.",
                "PANT" to "To breathe with short quick breaths.",
                "PLAT" to "A small plot of ground."
            )
        ),
        PuzzleLevel(
            levelNumber = 13,
            title = "Royal Crown",
            letters = listOf('C', 'R', 'O', 'W', 'N'),
            rows = 5,
            cols = 5,
            placements = listOf(
                BoardWordPlacement("CROWN", 0, 0, GridDirection.ACROSS, "A circular jeweled headdress worn by a monarch."),
                BoardWordPlacement("CROW", 0, 0, GridDirection.DOWN, "A large intelligent glossy black bird."),
                BoardWordPlacement("ROW", 0, 1, GridDirection.DOWN, "A neat line of items, or to paddle a boat."),
                BoardWordPlacement("OWN", 0, 2, GridDirection.DOWN, "To possess something as property."),
                BoardWordPlacement("WORN", 3, 0, GridDirection.ACROSS, "Damaged or faded from long use.")
            ),
            bonusDictionary = mapOf(
                "NOW" to "At the present moment.",
                "WON" to "Achieved victory in a contest.",
                "COW" to "A large domesticated farm animal.",
                "NOR" to "Used to introduce a further negative.",
                "CORN" to "Cereal grain grown on tall stalks.",
                "CON" to "To persuade deceitfully or study carefully."
            )
        ),
        PuzzleLevel(
            levelNumber = 14,
            title = "Bright Spark",
            letters = listOf('S', 'P', 'A', 'R', 'K'),
            rows = 4,
            cols = 5,
            placements = listOf(
                BoardWordPlacement("SPARK", 0, 0, GridDirection.ACROSS, "A tiny glowing ember or flash of inspiration."),
                BoardWordPlacement("SPAR", 0, 0, GridDirection.DOWN, "To practice boxing, or a strong wooden pole."),
                BoardWordPlacement("PARK", 0, 1, GridDirection.DOWN, "A leafy public area for rest and play."),
                BoardWordPlacement("ASK", 0, 2, GridDirection.DOWN, "To pose a question or make a request."),
                BoardWordPlacement("ARK", 2, 0, GridDirection.ACROSS, "A large wooden vessel or sacred chest.")
            ),
            bonusDictionary = mapOf(
                "PAR" to "Standard score or an average level.",
                "RAP" to "A quick sharp knock or rhythmic music.",
                "SAP" to "Vital fluid circulating in plants.",
                "SPA" to "A mineral spring or wellness retreat.",
                "RASP" to "A coarse metal file or hoarse sound."
            )
        ),
        PuzzleLevel(
            levelNumber = 15,
            title = "Secret Garden",
            letters = listOf('G', 'A', 'R', 'D', 'E', 'N'),
            rows = 5,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("GARDEN", 0, 0, GridDirection.ACROSS, "A peaceful plot for growing flowers and herbs."),
                BoardWordPlacement("GRADE", 0, 0, GridDirection.DOWN, "A mark of quality or gentle slope."),
                BoardWordPlacement("RANGE", 0, 2, GridDirection.DOWN, "A series of mountains or wide variety."),
                BoardWordPlacement("DARE", 0, 3, GridDirection.DOWN, "To summon the courage to try."),
                BoardWordPlacement("NEAR", 0, 5, GridDirection.DOWN, "Close at hand; not far away."),
                BoardWordPlacement("GEAR", 3, 2, GridDirection.ACROSS, "Toothed wheels or outdoor equipment.")
            ),
            bonusDictionary = mapOf(
                "DANGER" to "The possibility of harm or peril.",
                "RANGED" to "Arranged in a row or varied across limits.",
                "GRAND" to "Magnificent and imposing in scale.",
                "ANGER" to "Strong feeling of displeasure.",
                "DEAN" to "Head of a college faculty.",
                "READ" to "To look at and comprehend written words.",
                "DEAR" to "Deeply cherished or valued.",
                "EARN" to "To receive in return for effort.",
                "AGED" to "Having lived for a long time.",
                "AGE" to "Length of time a person has lived.",
                "EAR" to "Organ of hearing.",
                "ERA" to "A notable period in history.",
                "END" to "The final part of something.",
                "RED" to "The color of rubies and roses."
            )
        ),
        PuzzleLevel(
            levelNumber = 16,
            title = "Mountain Stream",
            letters = listOf('S', 'T', 'R', 'E', 'A', 'M'),
            rows = 5,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("STREAM", 0, 0, GridDirection.ACROSS, "A narrow flowing body of fresh water."),
                BoardWordPlacement("STEAM", 0, 0, GridDirection.DOWN, "Hot mist rising from heated water."),
                BoardWordPlacement("TEAM", 0, 1, GridDirection.DOWN, "Players or colleagues working together."),
                BoardWordPlacement("RATES", 0, 2, GridDirection.DOWN, "Measures of speed, cost, or frequency."),
                BoardWordPlacement("TEAR", 2, 2, GridDirection.ACROSS, "A droplet from the eye, or to pull apart."),
                BoardWordPlacement("MARE", 0, 5, GridDirection.DOWN, "An adult female horse."),
                BoardWordPlacement("MASTER", 4, 0, GridDirection.ACROSS, "Someone highly skilled in a craft.")
            ),
            bonusDictionary = mapOf(
                "SMART" to "Intelligent, neat, or stylish.",
                "STARE" to "To look fixedly with wide eyes.",
                "TAMER" to "More gentle, or one who trains animals.",
                "MEAT" to "Animal flesh used as food.",
                "MATE" to "A companion or chess checkmate.",
                "TAME" to "Gentle and accustomed to humans.",
                "EAST" to "Direction where the sun rises.",
                "SEAT" to "A place made for sitting.",
                "STAR" to "A shining celestial body.",
                "REST" to "To relax and recover energy.",
                "EAR" to "Organ of hearing.",
                "ART" to "Creative visual craft.",
                "EAT" to "To take in food.",
                "SEA" to "A large expanse of salt water."
            )
        ),
        PuzzleLevel(
            levelNumber = 17,
            title = "Silver Castle",
            letters = listOf('C', 'A', 'S', 'T', 'L', 'E'),
            rows = 5,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("CASTLE", 0, 0, GridDirection.ACROSS, "A grand fortified stone fortress."),
                BoardWordPlacement("CAST", 0, 0, GridDirection.DOWN, "To throw lightly, or actors in a show."),
                BoardWordPlacement("SLATE", 0, 2, GridDirection.DOWN, "Smooth dark-gray roofing stone."),
                BoardWordPlacement("TALE", 0, 3, GridDirection.DOWN, "A captivating story or legend."),
                BoardWordPlacement("EATS", 0, 5, GridDirection.DOWN, "Consumes a meal."),
                BoardWordPlacement("TEAS", 3, 2, GridDirection.ACROSS, "Aromatic brewed leaf infusions.")
            ),
            bonusDictionary = mapOf(
                "SCALE" to "An instrument for weighing, or to climb.",
                "CLEAT" to "A projection on a shoe or boat for grip.",
                "LEAST" to "Smallest in amount or degree.",
                "STALE" to "No longer fresh.",
                "STEAL" to "To take without permission.",
                "LATE" to "After the expected time.",
                "SALE" to "Exchange of goods for money.",
                "SEAL" to "A marine mammal, or a tight closure.",
                "SEAT" to "A chair or place to sit.",
                "LAST" to "Coming after all others.",
                "SALT" to "White mineral used to season food.",
                "CAT" to "A small domesticated feline.",
                "ACT" to "To take action or perform."
            )
        ),
        PuzzleLevel(
            levelNumber = 18,
            title = "Distant Planet",
            letters = listOf('P', 'L', 'A', 'N', 'E', 'T'),
            rows = 5,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("PLANET", 0, 0, GridDirection.ACROSS, "A large celestial world orbiting a star."),
                BoardWordPlacement("PLATE", 0, 0, GridDirection.DOWN, "A flat ceramic dish for serving meals."),
                BoardWordPlacement("LATE", 0, 1, GridDirection.DOWN, "Happening past the expected hour."),
                BoardWordPlacement("NEAT", 0, 3, GridDirection.DOWN, "Clean, tidy, and orderly."),
                BoardWordPlacement("TALE", 0, 5, GridDirection.DOWN, "A vivid story or adventure."),
                BoardWordPlacement("LANE", 1, 0, GridDirection.ACROSS, "A narrow country road or track."),
                BoardWordPlacement("EAT", 4, 0, GridDirection.ACROSS, "To chew and swallow food.")
            ),
            bonusDictionary = mapOf(
                "PLANT" to "A growing green herb, tree, or shrub.",
                "PLANE" to "A flat surface or winged aircraft.",
                "PANEL" to "A distinct flat section of a door or wall.",
                "LEANT" to "Rested against something at an angle.",
                "PALE" to "Light in shade or lacking color.",
                "PANT" to "To breathe rapidly.",
                "PLAN" to "A thoughtful scheme of action.",
                "LEAN" to "Slender, or to incline against.",
                "TAPE" to "A narrow adhesive strip.",
                "TEN" to "The number 10.",
                "TAP" to "A light touch or faucet.",
                "TEA" to "Steeped leafy beverage.",
                "ANT" to "Tiny industrious insect."
            )
        ),
        PuzzleLevel(
            levelNumber = 19,
            title = "Crisp Winter",
            letters = listOf('W', 'I', 'N', 'T', 'E', 'R'),
            rows = 4,
            cols = 6,
            placements = listOf(
                BoardWordPlacement("WINTER", 0, 0, GridDirection.ACROSS, "The frostiest season of the year."),
                BoardWordPlacement("WET", 0, 0, GridDirection.DOWN, "Covered or soaked with moisture."),
                BoardWordPlacement("TIER", 0, 3, GridDirection.DOWN, "One row or level above another."),
                BoardWordPlacement("RENT", 0, 5, GridDirection.DOWN, "Payment for using a home or item."),
                BoardWordPlacement("TIRE", 2, 0, GridDirection.ACROSS, "To grow weary, or a rubber wheel rim."),
                BoardWordPlacement("WIN", 1, 1, GridDirection.DOWN, "To finish first or succeed.")
            ),
            bonusDictionary = mapOf(
                "WRITE" to "To form letters and words on a surface.",
                "TWIN" to "One of two closely matched siblings.",
                "WREN" to "A tiny lively brown songbird.",
                "WRIT" to "A formal written legal command.",
                "WINE" to "Fermented grape beverage.",
                "WIRE" to "A thin flexible metal strand.",
                "TIN" to "A silvery metallic element.",
                "NET" to "Open-meshed woven fabric.",
                "TEN" to "The number 10.",
                "NEW" to "Recently made or discovered."
            )
        ),
        PuzzleLevel(
            levelNumber = 20,
            title = "Golden Harvest",
            letters = listOf('H', 'A', 'R', 'V', 'E', 'S', 'T'),
            rows = 5,
            cols = 7,
            placements = listOf(
                BoardWordPlacement("HARVEST", 0, 0, GridDirection.ACROSS, "Gathering mature crops from the fields."),
                BoardWordPlacement("HEART", 0, 0, GridDirection.DOWN, "Core center or vital pumping organ."),
                BoardWordPlacement("REST", 0, 2, GridDirection.DOWN, "Peaceful pause to recover strength."),
                BoardWordPlacement("VASE", 0, 3, GridDirection.DOWN, "A decorative vessel for holding cut flowers."),
                BoardWordPlacement("EARTH", 0, 4, GridDirection.DOWN, "Rich fertile soil or our planet."),
                BoardWordPlacement("STAR", 0, 5, GridDirection.DOWN, "A luminous point in the night sky."),
                BoardWordPlacement("TEAR", 0, 6, GridDirection.DOWN, "A drop from the eye, or to rip."),
                BoardWordPlacement("TRASH", 4, 0, GridDirection.ACROSS, "Discarded waste or refuse.")
            ),
            bonusDictionary = mapOf(
                "SHAVE" to "To trim hair close to the skin.",
                "SHARE" to "To divide and enjoy with others.",
                "STARE" to "To gaze steadily.",
                "HATE" to "Strong dislike.",
                "HEAT" to "High temperature or warmth.",
                "SAVE" to "To rescue or keep safe.",
                "SEAT" to "A place to sit.",
                "RATE" to "A measured speed or value.",
                "EAST" to "Direction of sunrise.",
                "HARE" to "Fast-running rabbit relative.",
                "HAVE" to "To own or hold.",
                "ART" to "Creative skill.",
                "TEA" to "Brewed leaf drink.",
                "SEA" to "Expansive salt water.",
                "RAT" to "Long-tailed rodent.",
                "HAT" to "Head covering."
            )
        )
    )

    val dailyPuzzles: List<PuzzleLevel> = listOf(
        PuzzleLevel(
            levelNumber = 0,
            title = "Daily: Meadow Song",
            letters = listOf('S', 'O', 'U', 'N', 'D'),
            rows = 3,
            cols = 5,
            placements = listOf(
                BoardWordPlacement("SOUND", 0, 0, GridDirection.ACROSS, "Vibrations heard as music, voice, or noise."),
                BoardWordPlacement("SUN", 0, 0, GridDirection.DOWN, "Our bright daytime star."),
                BoardWordPlacement("NOD", 0, 3, GridDirection.DOWN, "A brief downward dip of the head."),
                BoardWordPlacement("DUO", 0, 4, GridDirection.DOWN, "A pair of performers or partners."),
                BoardWordPlacement("UNDO", 2, 1, GridDirection.ACROSS, "To reverse or cancel a previous action.")
            ),
            bonusDictionary = mapOf(
                "SON" to "A male offspring.",
                "SOD" to "Surface grass and matted roots.",
                "DON" to "To put on an item of clothing.",
                "ONS" to "Short cricket side reference."
            ),
            dailyChallenge = true
        ),
        PuzzleLevel(
            levelNumber = 0,
            title = "Daily: Golden Cloud",
            letters = listOf('C', 'L', 'O', 'U', 'D'),
            rows = 4,
            cols = 5,
            placements = listOf(
                BoardWordPlacement("CLOUD", 0, 0, GridDirection.ACROSS, "A floating mass of water droplets in the sky."),
                BoardWordPlacement("COD", 0, 0, GridDirection.DOWN, "A popular Atlantic food fish."),
                BoardWordPlacement("LOUD", 0, 1, GridDirection.DOWN, "Strongly audible; high in volume."),
                BoardWordPlacement("OLD", 0, 2, GridDirection.DOWN, "Aged; having existed for a long time."),
                BoardWordPlacement("DUO", 0, 4, GridDirection.DOWN, "A pair working or performing together.")
            ),
            bonusDictionary = mapOf(
                "COLD" to "Chilly or low in temperature.",
                "CLOD" to "A lump of earth or clay.",
                "DOC" to "Informal term for a doctor or document.",
                "CUD" to "Partly digested food chewed by cattle."
            ),
            dailyChallenge = true
        ),
        PuzzleLevel(
            levelNumber = 0,
            title = "Daily: Warm Bread",
            letters = listOf('B', 'R', 'E', 'A', 'D'),
            rows = 5,
            cols = 5,
            placements = listOf(
                BoardWordPlacement("BREAD", 0, 0, GridDirection.ACROSS, "Warm baked staple loaf made from flour."),
                BoardWordPlacement("BARD", 0, 0, GridDirection.DOWN, "A traveling poet and storyteller."),
                BoardWordPlacement("RED", 0, 1, GridDirection.DOWN, "The color of embers and roses."),
                BoardWordPlacement("DEAR", 0, 4, GridDirection.DOWN, "Greatly loved or cherished."),
                BoardWordPlacement("EAR", 1, 1, GridDirection.ACROSS, "The organ used for hearing."),
                BoardWordPlacement("DARE", 3, 0, GridDirection.ACROSS, "To have the nerve to try something bold.")
            ),
            bonusDictionary = mapOf(
                "BEAR" to "A large forest mammal, or to endure.",
                "READ" to "To look at and understand written text.",
                "BEAD" to "A small pierced decorative sphere.",
                "DRAB" to "Lacking brightness or dull brown.",
                "ARE" to "Present tense of be.",
                "ERA" to "A notable period of time.",
                "BAD" to "Of poor quality.",
                "BED" to "A piece of furniture for sleeping.",
                "DAB" to "To press lightly."
            ),
            dailyChallenge = true
        )
    )

    fun levelByNumber(levelNumber: Int): PuzzleLevel {
        return campaignLevels.firstOrNull { it.levelNumber == levelNumber } ?: campaignLevels.first()
    }

    fun dailyForDate(calendar: Calendar = Calendar.getInstance()): PuzzleLevel {
        val year = calendar.get(Calendar.YEAR)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val index = ((year * 366 + dayOfYear) % dailyPuzzles.size).let {
            if (it < 0) it + dailyPuzzles.size else it
        }
        return dailyPuzzles[index]
    }
}
