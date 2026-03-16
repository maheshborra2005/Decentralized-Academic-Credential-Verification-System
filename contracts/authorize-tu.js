const { ethers } = require("ethers");

async function main() {
    // Connect to Ganache
    const provider = new ethers.JsonRpcProvider("http://127.0.0.1:7545");
    
    // Current contract details from application.yml
    const contractAddress = "0x59952a300FBe1e41846389516e67Bcc36b1E979f";
    const tuIssuerAddress = "0x397e8B24C444596Ecf7c289BD4014Dd5c8F1b5EE";
    
    // Use the TU private key from application.yml
    const privateKey = "0xae489c979ef5aa7586b8c5b665e211786f54341f7db73a69b3d29c7695187b52";
    const wallet = new ethers.Wallet(privateKey, provider);
    
    console.log("Contract address:", contractAddress);
    console.log("TU Issuer to authorize:", tuIssuerAddress);
    console.log("Using wallet:", wallet.address);
    
    // Contract ABI (just the functions we need)
    const contractABI = [
        "function authorizeIssuer(address issuer) external",
        "function isAuthorizedIssuer(address issuer) external view returns (bool)",
        "function owner() external view returns (address)"
    ];
    
    // Connect to contract
    const contract = new ethers.Contract(contractAddress, contractABI, wallet);
    
    try {
        // Check contract owner
        console.log("Checking contract owner...");
        const owner = await contract.owner();
        console.log("Contract owner:", owner);
        console.log("Current wallet:", wallet.address);
        
        // Check if already authorized
        console.log("Checking if TU issuer is already authorized...");
        const isAuthorized = await contract.isAuthorizedIssuer(tuIssuerAddress);
        console.log("Is already authorized:", isAuthorized);
        
        if (!isAuthorized) {
            console.log("Authorizing TU issuer...");
            const tx = await contract.authorizeIssuer(tuIssuerAddress);
            console.log("Transaction hash:", tx.hash);
            
            const receipt = await tx.wait();
            console.log("Transaction confirmed in block:", receipt.blockNumber);
            
            // Verify
            const isNowAuthorized = await contract.isAuthorizedIssuer(tuIssuerAddress);
            console.log("Is now authorized:", isNowAuthorized);
            
            if (isNowAuthorized) {
                console.log("✅ TU Issuer authorized successfully!");
            } else {
                console.log("❌ Authorization failed!");
            }
        } else {
            console.log("✅ TU Issuer is already authorized!");
        }
        
        // Also check and authorize MIT and OXF if needed
        const mitIssuerAddress = "0xBc9EcE0B5097E85ac65181e355E71c954C093BB7";
        const oxfIssuerAddress = "0x9C0bf486A1E14F137D011fF928F770b1fb19a4e5";
        
        console.log("\nChecking MIT issuer authorization...");
        const mitAuthorized = await contract.isAuthorizedIssuer(mitIssuerAddress);
        console.log("MIT authorized:", mitAuthorized);
        
        if (!mitAuthorized) {
            console.log("Authorizing MIT issuer...");
            const mitTx = await contract.authorizeIssuer(mitIssuerAddress);
            await mitTx.wait();
            console.log("✅ MIT Issuer authorized!");
        }
        
        console.log("\nChecking OXF issuer authorization...");
        const oxfAuthorized = await contract.isAuthorizedIssuer(oxfIssuerAddress);
        console.log("OXF authorized:", oxfAuthorized);
        
        if (!oxfAuthorized) {
            console.log("Authorizing OXF issuer...");
            const oxfTx = await contract.authorizeIssuer(oxfIssuerAddress);
            await oxfTx.wait();
            console.log("✅ OXF Issuer authorized!");
        }
        
    } catch (error) {
        console.error("❌ Error:", error.message);
        if (error.message.includes("Ownable: caller is not the owner")) {
            console.log("💡 Note: Only the contract owner can authorize issuers.");
            console.log("💡 Make sure you're using the correct private key for the contract owner.");
        }
    }
}

main()
    .then(() => process.exit(0))
    .catch((error) => {
        console.error("❌ Error:", error);
        process.exit(1);
    });