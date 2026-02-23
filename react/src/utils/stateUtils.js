// Parse state string into structured object
export const parseState = (stateString) => {
  if (!stateString) return { type: 'Unknown', fields: {} };
  
  // Check if it's a simplified format (like Cash$State or CommercialPaper$State)
  if (stateString.includes('$State')) {
    // Extract state type
    const typeMatch = stateString.match(/^(\w+\$\w+)/);
    const type = typeMatch ? typeMatch[1] : 'Unknown';
    
    // Extract fields
    const fields = {};
    const fieldMatches = stateString.match(/(\w+)=([^,]+)/g);
    
    if (fieldMatches) {
      fieldMatches.forEach(match => {
        const [key, value] = match.split('=');
        fields[key.trim()] = value.trim();
      });
    }
    
    return { type, fields };
  } 
  // Otherwise, it's an actual Corda state format
  else if (stateString.startsWith('Cash(')) {
    // Parse Cash state
    const type = 'Cash$State';
    const fields = {};
    
    // Extract amount and currency
    const amountMatch = stateString.match(/Cash\(([\d.]+)\s+([A-Z]+)/);
    if (amountMatch) {
      fields.amount = amountMatch[1] + ' ' + amountMatch[2];
    }
    
    // Extract issuer
    const issuerMatch = stateString.match(/issued by ([^ ]+ [^,]+)/);
    if (issuerMatch) {
      fields.issued = issuerMatch[1];
    }
    
    // Extract owner
    const ownerMatch = stateString.match(/owned by ([^)]+)/);
    if (ownerMatch) {
      fields.owner = ownerMatch[1];
    }
    
    return { type, fields };
  } 
  else if (stateString.startsWith('CommercialPaper(')) {
    // Parse CommercialPaper state
    const type = 'CommercialPaper$State';
    const fields = {};
    
    // Extract face value and currency
    const faceValueMatch = stateString.match(/CommercialPaper\(of ([\d.]+)\s+([A-Z]+)/);
    if (faceValueMatch) {
      fields.faceValue = faceValueMatch[1] + ' ' + faceValueMatch[2];
    }
    
    // Extract issuer
    const issuerMatch = stateString.match(/issued by ([^ ]+ [^,]+)/);
    if (issuerMatch) {
      fields.issued = issuerMatch[1];
    }
    
    // Extract maturity date
    const maturityMatch = stateString.match(/redeemable on ([^ ]+)/);
    if (maturityMatch) {
      fields.maturityDate = maturityMatch[1];
    }
    
    // Extract owner
    const ownerMatch = stateString.match(/owned by ([^)]+)/);
    if (ownerMatch) {
      fields.owner = ownerMatch[1];
    }
    
    return { type, fields };
  }
  
  // Default fallback
  return { type: 'Unknown', fields: { raw: stateString } };
};