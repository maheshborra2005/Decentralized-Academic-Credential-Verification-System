import React from 'react';
import {
  Box,
  Container,
  Typography,
  Button,
  Grid,
  Card,
  CardContent,
  AppBar,
  Toolbar,
} from '@mui/material';
import {
  School as SchoolIcon,
  Security as SecurityIcon,
  Verified as VerifiedIcon,
  Speed as SpeedIcon,
  Public as PublicIcon,
  AccountBalance as AccountBalanceIcon,
  PersonAdd as PersonAddIcon,
  Dashboard as DashboardIcon,
  Person as PersonIcon,
} from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';

const HomePage: React.FC = () => {
  const navigate = useNavigate();

  const features = [
    {
      icon: <SecurityIcon style={{ fontSize: 48 }} />,
      title: 'Blockchain Security',
      description: 'Immutable credential storage using advanced blockchain technology for maximum security and trust.',
    },
    {
      icon: <VerifiedIcon style={{ fontSize: 48 }} />,
      title: 'Instant Verification',
      description: 'Real-time credential verification with QR codes and digital signatures for immediate authenticity.',
    },
    {
      icon: <SpeedIcon style={{ fontSize: 48 }} />,
      title: 'Lightning Fast',
      description: 'Optimized performance with sub-second verification times and seamless user experience.',
    },
    {
      icon: <PublicIcon style={{ fontSize: 48 }} />,
      title: 'Global Access',
      description: 'Worldwide accessibility with multi-language support and international standards compliance.',
    },
    {
      icon: <AccountBalanceIcon style={{ fontSize: 48 }} />,
      title: 'University Network',
      description: 'Connected network of verified universities and educational institutions worldwide.',
    },
    {
      icon: <SchoolIcon style={{ fontSize: 48 }} />,
      title: 'Academic Excellence',
      description: 'Comprehensive credential management for degrees, certificates, and academic achievements.',
    },
  ];

  return (
    <Box style={{ minHeight: '100vh' }}>
      {/* Navigation Bar */}
      <AppBar 
        position="static" 
        style={{ 
          background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        }}
      >
        <Toolbar>
          <Box 
            style={{ 
              display: 'flex', 
              alignItems: 'center', 
              flexGrow: 1,
              cursor: 'pointer',
            }}
            onClick={() => navigate('/')}
          >
            <SchoolIcon 
              style={{ 
                marginRight: 16, 
                fontSize: 32,
                color: 'white',
              }} 
            />
            <Typography 
              variant="h6" 
              style={{ 
                fontWeight: 700,
                color: 'white',
              }}
            >
              AcademiChain
            </Typography>
          </Box>

          <Box style={{ display: 'flex', gap: 16 }}>
            <Button
              startIcon={<PersonIcon />}
              onClick={() => navigate('/student-login')}
              style={{
                color: 'white',
                borderColor: 'white',
                padding: '8px 24px',
                fontSize: '1rem',
                fontWeight: 600,
              }}
              variant="outlined"
            >
              Student Login
            </Button>
            <Button
              startIcon={<SecurityIcon />}
              onClick={() => navigate('/admin-login')}
              style={{
                color: 'white',
                borderColor: 'white',
                padding: '8px 24px',
                fontSize: '1rem',
                fontWeight: 600,
              }}
              variant="outlined"
            >
              Admin Login
            </Button>
            <Button
              startIcon={<VerifiedIcon />}
              onClick={() => navigate('/verification')}
              style={{
                background: 'linear-gradient(45deg, #f093fb, #f5576c)',
                color: 'white',
                padding: '8px 24px',
                fontSize: '1rem',
                fontWeight: 600,
              }}
              variant="contained"
            >
              Verify Credential
            </Button>
          </Box>
        </Toolbar>
      </AppBar>

      {/* Hero Section */}
      <Box
        style={{
          minHeight: '80vh',
          background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
          display: 'flex',
          alignItems: 'center',
          padding: '40px 0',
        }}
      >
        <Container maxWidth="lg">
          <Grid container spacing={4} alignItems="center">
            <Grid item xs={12} md={6}>
              <Box>
                <Typography
                  variant="h1"
                  style={{
                    fontSize: '3.5rem',
                    fontWeight: 800,
                    color: 'white',
                    marginBottom: 24,
                    textShadow: '0 4px 20px rgba(0, 0, 0, 0.3)',
                    lineHeight: 1.2,
                  }}
                >
                  Secure Academic Credentials on Blockchain
                </Typography>
                <Typography
                  variant="h5"
                  style={{
                    color: 'rgba(255, 255, 255, 0.9)',
                    marginBottom: 32,
                    fontWeight: 300,
                    lineHeight: 1.6,
                  }}
                >
                  Revolutionary blockchain-powered platform for issuing, managing, and verifying 
                  academic credentials with unmatched security and global accessibility.
                </Typography>
                <Box style={{ display: 'flex', gap: 16, flexWrap: 'wrap' }}>
                  <Button
                    size="large"
                    startIcon={<DashboardIcon />}
                    onClick={() => navigate('/student-login')}
                    style={{
                      background: 'linear-gradient(45deg, #f093fb, #f5576c)',
                      color: 'white',
                      padding: '12px 32px',
                      fontSize: '1.1rem',
                      fontWeight: 600,
                      borderRadius: 12,
                    }}
                    variant="contained"
                  >
                    Get Started
                  </Button>
                  <Button
                    size="large"
                    startIcon={<VerifiedIcon />}
                    onClick={() => navigate('/verification')}
                    style={{
                      color: 'white',
                      borderColor: 'rgba(255, 255, 255, 0.5)',
                      padding: '12px 32px',
                      fontSize: '1.1rem',
                      fontWeight: 600,
                      borderRadius: 12,
                      background: 'rgba(255, 255, 255, 0.1)',
                    }}
                    variant="outlined"
                  >
                    Verify Now
                  </Button>
                </Box>
              </Box>
            </Grid>
            <Grid item xs={12} md={6}>
              <Box
                style={{
                  height: '400px',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                }}
              >
                {/* Central Certificate */}
                <Box
                  style={{
                    width: 280,
                    height: 200,
                    background: 'rgba(255, 255, 255, 0.2)',
                    borderRadius: 16,
                    border: '2px solid rgba(255, 255, 255, 0.3)',
                    display: 'flex',
                    flexDirection: 'column',
                    alignItems: 'center',
                    justifyContent: 'center',
                    boxShadow: '0 20px 40px rgba(0, 0, 0, 0.2)',
                  }}
                >
                  <SchoolIcon style={{ fontSize: 48, color: 'white', marginBottom: 16 }} />
                  <Typography variant="h6" style={{ color: 'white', fontWeight: 600, textAlign: 'center' }}>
                    Digital Certificate
                  </Typography>
                  <Typography variant="body2" style={{ color: 'rgba(255, 255, 255, 0.8)', textAlign: 'center' }}>
                    Blockchain Verified
                  </Typography>
                </Box>
              </Box>
            </Grid>
          </Grid>
        </Container>
      </Box>

      {/* How It Works Section */}
      <Box
        style={{
          padding: '80px 0',
          background: 'white',
        }}
      >
        <Container maxWidth="lg">
          <Box style={{ textAlign: 'center', marginBottom: 64 }}>
            <Typography
              variant="h2"
              style={{
                fontSize: '3rem',
                fontWeight: 800,
                color: '#1e293b',
                marginBottom: 16,
              }}
            >
              How It Works
            </Typography>
            <Typography
              variant="h6"
              style={{
                color: '#64748b',
                fontWeight: 400,
                maxWidth: 600,
                margin: '0 auto',
              }}
            >
              Simple, secure, and efficient credential management in three easy steps
            </Typography>
          </Box>

          <Grid container spacing={6}>
            {[
              {
                step: '01',
                title: 'Issue Credentials',
                description: 'Universities and institutions issue digital credentials directly on the blockchain, ensuring authenticity and preventing fraud.',
                icon: <SchoolIcon style={{ fontSize: 64, color: '#667eea' }} />,
              },
              {
                step: '02',
                title: 'Store Securely',
                description: 'Credentials are stored immutably on the blockchain with advanced encryption, making them tamper-proof and globally accessible.',
                icon: <SecurityIcon style={{ fontSize: 64, color: '#764ba2' }} />,
              },
              {
                step: '03',
                title: 'Verify Instantly',
                description: 'Employers and verifiers can instantly authenticate credentials without contacting issuing institutions, saving time and resources.',
                icon: <VerifiedIcon style={{ fontSize: 64, color: '#f093fb' }} />,
              },
            ].map((step, index) => (
              <Grid item xs={12} md={4} key={index}>
                <Box style={{ textAlign: 'center', position: 'relative' }}>
                  <Box
                    style={{
                      position: 'absolute',
                      top: -20,
                      left: '50%',
                      transform: 'translateX(-50%)',
                      background: 'linear-gradient(45deg, #667eea, #764ba2)',
                      color: 'white',
                      width: 60,
                      height: 60,
                      borderRadius: '50%',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      fontSize: '1.5rem',
                      fontWeight: 800,
                      boxShadow: '0 8px 25px rgba(102, 126, 234, 0.3)',
                      zIndex: 10,
                    }}
                  >
                    {step.step}
                  </Box>
                  <Box
                    style={{
                      background: 'linear-gradient(135deg, #f8fafc, #e2e8f0)',
                      borderRadius: 20,
                      padding: '60px 32px 32px',
                      height: '100%',
                      border: '1px solid rgba(102, 126, 234, 0.1)',
                      transition: 'transform 0.3s ease, box-shadow 0.3s ease',
                    }}
                    onMouseEnter={(e) => {
                      e.currentTarget.style.transform = 'translateY(-8px)';
                      e.currentTarget.style.boxShadow = '0 20px 40px rgba(102, 126, 234, 0.15)';
                    }}
                    onMouseLeave={(e) => {
                      e.currentTarget.style.transform = 'translateY(0)';
                      e.currentTarget.style.boxShadow = 'none';
                    }}
                  >
                    <Box style={{ marginBottom: 24 }}>
                      {step.icon}
                    </Box>
                    <Typography
                      variant="h5"
                      style={{
                        fontWeight: 700,
                        color: '#1e293b',
                        marginBottom: 16,
                      }}
                    >
                      {step.title}
                    </Typography>
                    <Typography
                      variant="body1"
                      style={{
                        color: '#64748b',
                        lineHeight: 1.7,
                      }}
                    >
                      {step.description}
                    </Typography>
                  </Box>
                </Box>
              </Grid>
            ))}
          </Grid>
        </Container>
      </Box>

      {/* Features Section */}
      <Box
        style={{
          padding: '80px 0',
          background: 'linear-gradient(180deg, #f8fafc 0%, #e2e8f0 100%)',
        }}
      >
        <Container maxWidth="lg">
          <Box style={{ textAlign: 'center', marginBottom: 64 }}>
            <Typography
              variant="h2"
              style={{
                fontSize: '3rem',
                fontWeight: 800,
                color: '#667eea',
                marginBottom: 16,
              }}
            >
              Why Choose AcademiChain?
            </Typography>
            <Typography
              variant="h6"
              style={{
                color: '#64748b',
                fontWeight: 400,
                maxWidth: 600,
                margin: '0 auto',
              }}
            >
              Experience the future of academic credential management with cutting-edge blockchain technology
            </Typography>
          </Box>

          <Grid container spacing={4}>
            {features.map((feature, index) => (
              <Grid item xs={12} md={6} lg={4} key={index}>
                <Card
                  style={{
                    height: '100%',
                    background: 'white',
                    borderRadius: 16,
                    boxShadow: '0 4px 20px rgba(0, 0, 0, 0.1)',
                    transition: 'transform 0.3s ease, box-shadow 0.3s ease',
                    cursor: 'pointer',
                  }}
                  onMouseEnter={(e) => {
                    e.currentTarget.style.transform = 'translateY(-8px)';
                    e.currentTarget.style.boxShadow = '0 20px 40px rgba(102, 126, 234, 0.2)';
                  }}
                  onMouseLeave={(e) => {
                    e.currentTarget.style.transform = 'translateY(0)';
                    e.currentTarget.style.boxShadow = '0 4px 20px rgba(0, 0, 0, 0.1)';
                  }}
                >
                  <CardContent style={{ padding: 32, textAlign: 'center' }}>
                    <Box
                      style={{
                        marginBottom: 24,
                        color: '#64748b',
                        display: 'inline-block',
                      }}
                    >
                      {feature.icon}
                    </Box>
                    <Typography
                      variant="h5"
                      style={{
                        fontWeight: 700,
                        color: '#1e293b',
                        marginBottom: 16,
                      }}
                    >
                      {feature.title}
                    </Typography>
                    <Typography
                      variant="body1"
                      style={{
                        color: '#64748b',
                        lineHeight: 1.7,
                      }}
                    >
                      {feature.description}
                    </Typography>
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>
        </Container>
      </Box>

      {/* Testimonials Section */}
      <Box
        style={{
          padding: '80px 0',
          background: 'white',
        }}
      >
        <Container maxWidth="lg">
          <Box style={{ textAlign: 'center', marginBottom: 64 }}>
            <Typography
              variant="h2"
              style={{
                fontSize: '3rem',
                fontWeight: 800,
                color: '#1e293b',
                marginBottom: 16,
              }}
            >
              Trusted by Leading Institutions
            </Typography>
            <Typography
              variant="h6"
              style={{
                color: '#64748b',
                fontWeight: 400,
                maxWidth: 600,
                margin: '0 auto',
              }}
            >
              See what universities, students, and employers are saying about AcademiChain
            </Typography>
          </Box>

          <Grid container spacing={4}>
            {[
              {
                quote: "AcademiChain has revolutionized how we issue and manage student credentials. The blockchain technology ensures our certificates are tamper-proof and globally verifiable.",
                author: "Dr. Sarah Johnson",
                position: "Registrar, Stanford University",
                avatar: "👩‍🎓",
              },
              {
                quote: "As a hiring manager, I love how quickly I can verify candidate credentials. What used to take weeks now happens in seconds with complete confidence in authenticity.",
                author: "Michael Chen",
                position: "HR Director, Tech Corp",
                avatar: "👨‍💼",
              },
              {
                quote: "Having my degrees on the blockchain gives me peace of mind. I can share my credentials instantly with employers worldwide without worrying about verification delays.",
                author: "Emily Rodriguez",
                position: "Graduate Student",
                avatar: "👩‍🎓",
              },
            ].map((testimonial, index) => (
              <Grid item xs={12} md={4} key={index}>
                <Card
                  style={{
                    height: '100%',
                    background: 'linear-gradient(135deg, #f8fafc, #ffffff)',
                    borderRadius: 20,
                    border: '1px solid rgba(102, 126, 234, 0.1)',
                    transition: 'transform 0.3s ease, box-shadow 0.3s ease',
                  }}
                  onMouseEnter={(e) => {
                    e.currentTarget.style.transform = 'translateY(-8px)';
                    e.currentTarget.style.boxShadow = '0 20px 40px rgba(102, 126, 234, 0.15)';
                  }}
                  onMouseLeave={(e) => {
                    e.currentTarget.style.transform = 'translateY(0)';
                    e.currentTarget.style.boxShadow = 'none';
                  }}
                >
                  <CardContent style={{ padding: 32 }}>
                    <Typography
                      variant="body1"
                      style={{
                        color: '#1e293b',
                        lineHeight: 1.7,
                        marginBottom: 24,
                        fontStyle: 'italic',
                        fontSize: '1.1rem',
                      }}
                    >
                      "{testimonial.quote}"
                    </Typography>
                    <Box style={{ display: 'flex', alignItems: 'center' }}>
                      <Box
                        style={{
                          width: 50,
                          height: 50,
                          borderRadius: '50%',
                          background: 'linear-gradient(45deg, #667eea, #764ba2)',
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center',
                          fontSize: '1.5rem',
                          marginRight: 16,
                        }}
                      >
                        {testimonial.avatar}
                      </Box>
                      <Box>
                        <Typography variant="h6" style={{ fontWeight: 600, color: '#1e293b', marginBottom: 4 }}>
                          {testimonial.author}
                        </Typography>
                        <Typography variant="body2" style={{ color: '#64748b' }}>
                          {testimonial.position}
                        </Typography>
                      </Box>
                    </Box>
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>
        </Container>
      </Box>

      {/* Statistics Section */}
      <Box
        style={{
          padding: '80px 0',
          background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        }}
      >
        <Container maxWidth="lg">
          <Grid container spacing={4} style={{ textAlign: 'center' }}>
            {[
              { number: '10,000+', label: 'Verified Credentials', icon: <VerifiedIcon /> },
              { number: '500+', label: 'Partner Universities', icon: <SchoolIcon /> },
              { number: '99.9%', label: 'Security Rating', icon: <SecurityIcon /> },
              { number: '50+', label: 'Countries Served', icon: <PublicIcon /> },
            ].map((stat, index) => (
              <Grid item xs={6} md={3} key={index}>
                <Box>
                  <Box
                    style={{
                      marginBottom: 16,
                      color: 'white',
                      display: 'inline-block',
                      padding: 16,
                      borderRadius: '50%',
                      background: 'rgba(255, 255, 255, 0.1)',
                      border: '1px solid rgba(255, 255, 255, 0.2)',
                    }}
                  >
                    {stat.icon}
                  </Box>
                  <Typography
                    variant="h3"
                    style={{
                      fontWeight: 800,
                      color: 'white',
                      marginBottom: 8,
                      textShadow: '0 2px 10px rgba(0, 0, 0, 0.3)',
                    }}
                  >
                    {stat.number}
                  </Typography>
                  <Typography
                    variant="h6"
                    style={{
                      color: 'rgba(255, 255, 255, 0.9)',
                      fontWeight: 400,
                    }}
                  >
                    {stat.label}
                  </Typography>
                </Box>
              </Grid>
            ))}
          </Grid>
        </Container>
      </Box>

      {/* FAQ Section */}
      <Box
        style={{
          padding: '80px 0',
          background: 'linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%)',
        }}
      >
        <Container maxWidth="md">
          <Box style={{ textAlign: 'center', marginBottom: 64 }}>
            <Typography
              variant="h2"
              style={{
                fontSize: '3rem',
                fontWeight: 800,
                color: '#1e293b',
                marginBottom: 16,
              }}
            >
              Frequently Asked Questions
            </Typography>
            <Typography
              variant="h6"
              style={{
                color: '#64748b',
                fontWeight: 400,
              }}
            >
              Everything you need to know about blockchain-based academic credentials
            </Typography>
          </Box>

          <Box>
            {[
              {
                question: "How secure are blockchain-based credentials?",
                answer: "Blockchain credentials are extremely secure due to cryptographic hashing, distributed ledger technology, and immutable record-keeping. Once issued, credentials cannot be altered, forged, or deleted, providing the highest level of security available."
              },
              {
                question: "Can employers verify credentials without contacting universities?",
                answer: "Yes! Employers can instantly verify credentials using our verification portal. The blockchain contains all necessary information to authenticate credentials without requiring communication with issuing institutions."
              },
              {
                question: "What happens if I lose access to my digital wallet?",
                answer: "Your credentials remain safe on the blockchain. We provide multiple recovery options including backup phrases, email recovery, and institutional verification to help you regain access to your credentials."
              },
              {
                question: "Are blockchain credentials accepted globally?",
                answer: "Our platform follows international standards and is designed for global acceptance. Many countries and institutions are already recognizing blockchain-based credentials as valid proof of academic achievement."
              },
              {
                question: "How much does it cost to use AcademiChain?",
                answer: "For students, accessing and sharing credentials is free. Universities pay a small fee per credential issued, which is significantly lower than traditional verification costs. Employers can verify credentials at no cost."
              }
            ].map((faq, index) => (
              <Box
                key={index}
                style={{
                  background: 'white',
                  borderRadius: 16,
                  padding: 32,
                  marginBottom: 16,
                  border: '1px solid rgba(102, 126, 234, 0.1)',
                  transition: 'box-shadow 0.3s ease',
                }}
                onMouseEnter={(e) => {
                  e.currentTarget.style.boxShadow = '0 8px 25px rgba(102, 126, 234, 0.1)';
                }}
                onMouseLeave={(e) => {
                  e.currentTarget.style.boxShadow = 'none';
                }}
              >
                <Typography
                  variant="h6"
                  style={{
                    fontWeight: 600,
                    color: '#1e293b',
                    marginBottom: 12,
                  }}
                >
                  {faq.question}
                </Typography>
                <Typography
                  variant="body1"
                  style={{
                    color: '#64748b',
                    lineHeight: 1.7,
                  }}
                >
                  {faq.answer}
                </Typography>
              </Box>
            ))}
          </Box>
        </Container>
      </Box>

      {/* Call to Action Section */}
      <Box
        style={{
          padding: '80px 0',
          background: 'linear-gradient(180deg, #1e293b 0%, #0f172a 100%)',
          textAlign: 'center',
        }}
      >
        <Container maxWidth="md">
          <Typography
            variant="h2"
            style={{
              fontSize: '3rem',
              fontWeight: 800,
              color: 'white',
              marginBottom: 24,
              textShadow: '0 4px 20px rgba(0, 0, 0, 0.5)',
            }}
          >
            Ready to Secure Your Academic Future?
          </Typography>
          <Typography
            variant="h6"
            style={{
              color: 'rgba(255, 255, 255, 0.8)',
              marginBottom: 40,
              fontWeight: 300,
              lineHeight: 1.6,
            }}
          >
            Join thousands of students, universities, and employers who trust AcademiChain 
            for secure, verifiable academic credentials.
          </Typography>
          <Box style={{ display: 'flex', gap: 24, justifyContent: 'center', flexWrap: 'wrap' }}>
            <Button
              size="large"
              startIcon={<PersonIcon />}
              onClick={() => navigate('/student-login')}
              style={{
                background: 'linear-gradient(45deg, #667eea, #764ba2)',
                color: 'white',
                padding: '16px 40px',
                fontSize: '1.2rem',
                fontWeight: 600,
                borderRadius: 12,
                minWidth: 200,
              }}
              variant="contained"
            >
              Student Portal
            </Button>
            <Button
              size="large"
              startIcon={<SecurityIcon />}
              onClick={() => navigate('/admin-login')}
              style={{
                background: 'linear-gradient(45deg, #f093fb, #f5576c)',
                color: 'white',
                padding: '16px 40px',
                fontSize: '1.2rem',
                fontWeight: 600,
                borderRadius: 12,
                minWidth: 200,
              }}
              variant="contained"
            >
              Admin Portal
            </Button>
            <Button
              size="large"
              startIcon={<VerifiedIcon />}
              onClick={() => navigate('/verification')}
              style={{
                color: 'white',
                borderColor: 'rgba(255, 255, 255, 0.5)',
                padding: '16px 40px',
                fontSize: '1.2rem',
                fontWeight: 600,
                borderRadius: 12,
                background: 'rgba(255, 255, 255, 0.05)',
                minWidth: 200,
              }}
              variant="outlined"
            >
              Verify Credentials
            </Button>
          </Box>
        </Container>
      </Box>

      {/* Footer */}
      <Box
        style={{
          padding: '48px 0',
          background: '#0f172a',
          borderTop: '1px solid rgba(255, 255, 255, 0.1)',
        }}
      >
        <Container maxWidth="lg">
          <Grid container spacing={4} alignItems="center">
            <Grid item xs={12} md={6}>
              <Box style={{ display: 'flex', alignItems: 'center', marginBottom: 16 }}>
                <SchoolIcon style={{ marginRight: 16, fontSize: 32, color: '#667eea' }} />
                <Typography
                  variant="h6"
                  style={{
                    fontWeight: 700,
                    color: '#667eea',
                  }}
                >
                  AcademiChain
                </Typography>
              </Box>
              <Typography
                variant="body2"
                style={{
                  color: 'rgba(255, 255, 255, 0.6)',
                  maxWidth: 400,
                }}
              >
                Revolutionizing academic credential verification through blockchain technology. 
                Secure, fast, and globally accessible.
              </Typography>
            </Grid>
            <Grid item xs={12} md={6} style={{ textAlign: 'right' }}>
              <Typography
                variant="body2"
                style={{
                  color: 'rgba(255, 255, 255, 0.6)',
                  marginBottom: 8,
                }}
              >
                © 2024 AcademiChain. All rights reserved.
              </Typography>
              <Typography
                variant="body2"
                style={{
                  color: 'rgba(255, 255, 255, 0.4)',
                }}
              >
                Built with ❤️ for the future of education
              </Typography>
            </Grid>
          </Grid>
        </Container>
      </Box>
    </Box>
  );
};

export default HomePage;