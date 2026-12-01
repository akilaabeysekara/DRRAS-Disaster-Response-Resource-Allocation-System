
export interface ChatbotResponse {
  keywords: string[];
  response: string;
}

export const chatbotResponses: ChatbotResponse[] = [
  {
    keywords: ["hello", "hi", "hey"],
    response:
      "Hello! I'm the DRRAS Assistant. How can I help you with disaster response today?"
  },
  {
    keywords: ["shelter", "safe place", "refuge"],
    response:
      "You can find available shelters through the Find Shelter section. Please check the latest shelter information before traveling."
  },
  {
    keywords: ["flood", "flooding"],
    response:
      "During a flood, move to higher ground, avoid walking or driving through floodwater, and follow official evacuation instructions."
  },
  {
    keywords: ["first aid", "injury", "injured"],
    response:
      "For first aid, ensure your surroundings are safe, contact emergency services when necessary, and provide assistance only within your training."
  },
  {
    keywords: ["evacuation", "evacuate"],
    response:
      "Follow official evacuation instructions, take essential supplies, and use designated evacuation routes when available."
  },
  {
    keywords: ["food", "donation", "donate"],
    response:
      "You can use the Donations section to explore disaster relief contributions and available assistance."
  },
  {
    keywords: ["help", "emergency"],
    response:
      "I can help you with shelters, evacuation, flood safety, first aid, and disaster-related information. What would you like to know?"
  }
];

export const getChatbotResponse = (message: string): string => {
  const normalizedMessage = message.toLowerCase().trim();

  const matchedResponse = chatbotResponses.find((item) =>
    item.keywords.some((keyword) =>
      normalizedMessage.includes(keyword)
    )
  );

  if (matchedResponse) {
    return matchedResponse.response;
  }

  return "I'm sorry, I don't have information about that yet. Try asking about shelters, floods, evacuation, first aid, or emergency assistance.";
};