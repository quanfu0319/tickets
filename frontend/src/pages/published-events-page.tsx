import RandomEventImage from "@/components/random-event-image";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader } from "@/components/ui/card";
import {
  PublishedEventDetails,
  PublishedEventTicketTypeDetails,
} from "@/domain/domain";
// 更改
import {
  DiscountedTicketTypeResponse,
  getPublishedEvent,
  validatePromoCode,
} from "@/lib/api";
import { AlertCircle, MapPin } from "lucide-react";
import { useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";
import { Link, useNavigate, useParams } from "react-router";

const PublishedEventsPage: React.FC = () => {
  // 更改
  const { isAuthenticated, isLoading, signinRedirect, signoutRedirect, user } =
    useAuth();
  const navigate = useNavigate();
  const { id } = useParams();
  const [error, setError] = useState<string | undefined>();
  const [publishedEvent, setPublishedEvent] = useState<
    PublishedEventDetails | undefined
  >();
  const [selectedTicketType, setSelectedTicketType] = useState<
    PublishedEventTicketTypeDetails | undefined
  >();

  // 新增折扣碼與折後票價狀態
  const [promoCodeInput, setPromoCodeInput] = useState("");
  const [appliedPromoCode, setAppliedPromoCode] = useState<string | null>(null);
  const [promoMessage, setPromoMessage] = useState<string | undefined>(undefined);
  const [discountedTickets, setDiscountedTickets] = useState<
    DiscountedTicketTypeResponse[]
  >([]);
  const [isApplyingPromo, setIsApplyingPromo] = useState(false);

  useEffect(() => {
    if (!id) {
      setError("ID must be provided!");
      return;
    }

    const doUseEffect = async () => {
      try {
        const eventData = await getPublishedEvent(id);
        setPublishedEvent(eventData);
        if (eventData.ticketTypes.length > 0) {
          setSelectedTicketType(eventData.ticketTypes[0]);
        }
      } catch (err) {
        if (err instanceof Error) {
          setError(err.message);
        } else if (typeof err === "string") {
          setError(err);
        } else {
          setError("An unknown error has occurred");
        }
      }
    };
    doUseEffect();
  }, [id]);

  // 取得某票種目前應該顯示的價格（有折扣碼且有對應資料就用 discountedPrice，否則用原價）
  const getDisplayPrice = (ticketType?: PublishedEventTicketTypeDetails) => {
    if (!ticketType) return undefined;
    const matched = discountedTickets.find(
      (item) => item.ticketTypeId === ticketType.id
    );
    return matched ? matched.discountedPrice : ticketType.price;
  };

  const hasDiscount = (ticketType?: PublishedEventTicketTypeDetails) => {
    if (!ticketType) return false;
    return discountedTickets.some(
      (item) => item.ticketTypeId === ticketType.id
    );
  };

  const handleApplyPromoCode = async () => {
  const trimmed = promoCodeInput.trim();
  if (!trimmed) {
    setAppliedPromoCode(null);
    setDiscountedTickets([]);
    setPromoMessage("Please enter a promo code.");
    return;
  }
  if (!id) return;

  setIsApplyingPromo(true);
  setPromoMessage(undefined);

  try {
    const data = await validatePromoCode(id, trimmed, user?.access_token);
    setAppliedPromoCode(trimmed);
    setDiscountedTickets(data);
    setPromoMessage(`Applied: ${trimmed}`);
  } catch (err) {
    setAppliedPromoCode(null);
    setDiscountedTickets([]);
    setPromoMessage(
      err instanceof Error ? err.message : "Invalid or expired promo code.",
    );
  } finally {
    setIsApplyingPromo(false);
  }
};

  if (error) {
    return (
      <div className="min-h-screen bg-black text-white">
        <Alert variant="destructive" className="bg-gray-900 border-red-700">
          <AlertCircle className="h-4 w-4" />
          <AlertTitle>Error</AlertTitle>
          <AlertDescription>{error}</AlertDescription>
        </Alert>
      </div>
    );
  }

  if (isLoading) {
    return <p>Loading...</p>;
  }

  const selectedDisplayPrice = getDisplayPrice(selectedTicketType);
  const selectedHasDiscount = hasDiscount(selectedTicketType);

  return (
    <div className="bg-black min-h-screen text-white">
      {/* Nav */}
      <div className="flex justify-end p-4 container mx-auto">
        {isAuthenticated ? (
          <div className="flex gap-4">
            <Button
              onClick={() => navigate("/dashboard/events")}
              className="cursor-pointer"
            >
              Dashboard
            </Button>
            <Button
              className="cursor-pointer"
              onClick={() => signoutRedirect()}
            >
              Log out
            </Button>
          </div>
        ) : (
          <div className="flex gap-4">
            <Button className="cursor-pointer" onClick={() => signinRedirect()}>
              Log in
            </Button>
          </div>
        )}
      </div>

      <main className="container mx-auto px-4 py-16">
        {/* Header */}
        <div className="grid grid-cols-2 gap-8 max-w-5xl mx-auto mb-8">
          {/* Left Column */}
          <div className="space-y-4">
            <h1 className="text-3xl font-bold">{publishedEvent?.name}</h1>
            <p className="text-lg flex gap-2 text-gray-300">
              <MapPin />
              {publishedEvent?.venue}
            </p>

            {/* 新增折扣碼 */}
            <div className="pt-2 max-w-sm space-y-2">
              <label
                htmlFor="published-event-promo-code"
                className="block text-sm font-medium text-gray-300"
              >
                Promo Code
              </label>
              <div className="flex gap-2">
                <input
                  id="published-event-promo-code"
                  type="text"
                  value={promoCodeInput}
                  onChange={(e) => {
                    setPromoCodeInput(e.target.value);
                    setPromoMessage(undefined);
                  }}
                  placeholder="Enter promo code (e.g. HAPPY2026)"
                  className="flex-1 rounded-md border border-gray-700 bg-gray-900 px-3 py-2 text-sm text-white placeholder-gray-500 focus:border-purple-500 focus:outline-none"
                />
                <button
                  type="button"
                  disabled={isApplyingPromo}
                  onClick={handleApplyPromoCode}
                  className="rounded-md bg-purple-700 px-4 py-2 text-sm font-medium text-white hover:bg-purple-500 disabled:opacity-50 cursor-pointer"
                >
                  {isApplyingPromo ? "Applying..." : "Apply"}
                </button>
              </div>
              {promoMessage && (
                <p className="text-xs text-purple-300">{promoMessage}</p>
              )}
            </div>
          </div>

          {/* Right Column */}
          <div className="bg-gray-600 rounded-lg w-full max-w-sm overflow-hidden">
            <RandomEventImage />
          </div>
        </div>

        <h2 className="text-2xl font-bold mb-6">Available Tickets</h2>
        <div className="flex gap-2">
          {/* Left */}
          <div className="w-1/2">
            {publishedEvent?.ticketTypes?.map((ticketType) => {
              const displayPrice = getDisplayPrice(ticketType);
              const isDiscounted = hasDiscount(ticketType);

              return (
                <Card
                  className="bg-gray-800 border-gray-600 hover:bg-gray-700 text-white cursor-pointer gap-0 mb-2"
                  key={ticketType.id}
                  onClick={() => setSelectedTicketType(ticketType)}
                >
                  <CardHeader>
                    <div className="flex justify-between items-center">
                      <h3 className="text-lg font-semibold">
                        {ticketType.name}
                      </h3>
                      <div className="text-right">
                        {isDiscounted && (
                          <span className="text-sm text-gray-400 line-through mr-2">
                            ${ticketType.price}
                          </span>
                        )}
                        <span className="text-xl font-bold text-purple-300">
                          ${displayPrice}
                        </span>
                      </div>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <p className="text-gray-300 text-sm">
                      {ticketType.description}
                    </p>
                  </CardContent>
                </Card>
              );
            })}
          </div>

          {/* Right */}
          <div className="w-1/2 text-white">
            <div className="bg-gray-800 rounded-lg p-6 border border-gray-600">
              <h2 className="text-2xl font-bold">{selectedTicketType?.name}</h2>
              <div className="mb-6">
                {selectedHasDiscount && (
                  <span className="text-lg text-gray-400 line-through mr-2">
                    ${selectedTicketType?.price}
                  </span>
                )}
                <span className="text-3xl font-bold text-purple-300">
                  ${selectedDisplayPrice}
                </span>
              </div>
              <div className="mb-6">
                <p className="text-gray-300">
                  {selectedTicketType?.description}
                </p>
              </div>
              <Link
                to={`/events/${publishedEvent?.id}/purchase/${selectedTicketType?.id}${
                  appliedPromoCode
                    ? `?promoCode=${encodeURIComponent(appliedPromoCode)}`
                    : ""
                }`}
              >
                <Button className="w-full bg-purple-600 hover:bg-purple-700 cursor-pointer">
                  Purchase Ticket
                </Button>
              </Link>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
};

export default PublishedEventsPage;