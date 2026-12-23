const { createApp } = Vue;

createApp({
    data() {
        return {
            game: null,
            fileName: "",
            error: ""
        };
    },

    computed: {
        sections() {
            if (!this.game) return [];

            return [
                {
                    title: "Dealer",
                    cards: this.game.dealerCards
                },
                {
                    title: "Community Cards",
                    cards: this.game.communityCards
                },
                {
                    title: "Player",
                    cards: this.game.playerCards
                }
            ];
        }
    },

    methods: {
        async loadFile(event) {
            const file = event.target.files[0];

            if (!file) return;

            this.fileName = file.name;
            this.error = "";
            this.game = null;

            try {
                const content = await file.text();
                const name = file.name.toLowerCase();

                if (name.endsWith(".json")) {
                    this.game = JSON.parse(content);
                } else if (name.endsWith(".xml")) {
                    this.game = this.parseXml(content);
                } else {
                    throw new Error("Unsupported file format");
                }
            } catch (error) {
                this.error = "Unable to load game: " + error.message;
            }
        },

        parseXml(content) {
            const parser = new DOMParser();
            const xml = parser.parseFromString(content, "application/xml");

            if (xml.querySelector("parsererror")) {
                throw new Error("Invalid XML");
            }

            const root = xml.documentElement;

            if (root.tagName !== "game") {
                throw new Error("Invalid game file");
            }

            const read = tag =>
                root.querySelector(tag).textContent.trim();

            const readCards = section =>
                Array.from(root.querySelectorAll(`${section} > card`))
                    .map(card => ({
                        rank: card.querySelector("rank").textContent.trim(),
                        suit: card.querySelector("suit").textContent.trim()
                    }));

            return {
                phase: read("phase"),
                playerBalance: Number(read("playerBalance")),
                ante: Number(read("ante")),
                blind: Number(read("blind")),
                playBet: Number(read("playBet")),
                folded: read("folded") === "true",
                playerCards: readCards("playerCards"),
                dealerCards: readCards("dealerCards"),
                communityCards: readCards("communityCards")
            };
        },

        rankLabel(rank) {
            const ranks = {
                Two: "2", Three: "3", Four: "4",
                Five: "5", Six: "6", Seven: "7",
                Eight: "8", Nine: "9", Ten: "10",
                Jack: "J", Queen: "Q", King: "K", Ace: "A"
            };

            return ranks[rank] || rank;
        },

        suitSymbol(suit) {
            const suits = {
                Hearts: "♥",
                Diamond: "♦",
                Spades: "♠",
                Clubs: "♣"
            };

            return suits[suit] || suit;
        },

        isRed(suit) {
            return suit === "Hearts" || suit === "Diamond";
        }
    }
}).mount("#app");