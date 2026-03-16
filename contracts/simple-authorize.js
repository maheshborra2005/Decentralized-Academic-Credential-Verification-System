const { ethers } = require("ethers");

async function main() {
    // Connect to Ganache
    const provider = new ethers.JsonRpcProvider("http://127.0.0.1:7545");
    
    // Contract details
    const contractAddress = "0x5FbDB2315678afecb367f032d93F642f64180aa3";
    const issuerToAuthorize = "0x000352af44dea06F01a5c5419429bEe972a68779";
    
    // Use the first account (contract owner) from your mnemonic
    const privateKey = "0xfb403f8dd4421bf48f6b39a66b628f39f0e2aa02743f2a360206c88666c7f1e4";
    const wallet = new ethers.Wallet(privateKey, provider);
    
    console.log("Contract address:", contractAddress);
    console.log("Issuer to authorize:", issuerToAuthorize);
    console.log("Using wallet:", wallet.address);
    
    // Contract ABI (just the functions we need)
    const contractABI = [
        "function authorizeIssuer(address issuer) external",
        "function isAuthorizedIssuer(address issuer) external view returns (bool)"
    ];
    
    // Connect to contract
    const contract = new ethers.Contract(contractAddress, contractABI, wallet);
    
    try {
        // Check if already authorized
        console.log("Checking if issuer is already authorized...");
        const isAuthorized = await contract.isAuthorizedIssuer(issuerToAuthorize);
        console.log("Is already authorized:", isAuthorized);
        
        if (!isAuthorized) {
            console.log("Authorizing issuer...");
            const tx = await contract.authorizeIssuer(issuerToAuthorize);
            console.log("Transaction hash:", tx.hash);
            
            const receipt = await tx.wait();
            console.log("Transaction confirmed in block:", receipt.blockNumber);
            
            // Verify
            const isNowAuthorized = await contract.isAuthorizedIssuer(issuerToAuthorize);
            console.log("Is now authorized:", isNowAuthorized);
            
            if (isNowAuthorized) {
                console.log("✅ Issuer authorized successfully!");
            } else {
                console.log("❌ Authorization failed!");
            }
        } else {
            console.log("✅ Issuer is already authorized!");
        }
    } catch (error) {
        console.error("❌ Error:", error.message);
    }
}

main()
    .then(() => process.exit(0))
    .catch((error) => {
        console.error("❌ Error:", error);
        process.exit(1);
    });